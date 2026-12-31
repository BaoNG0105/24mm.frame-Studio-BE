package com.studio24mm.service.impl;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.studio24mm.dto.request.LoginRequest;
import com.studio24mm.dto.request.RegisterRequest;
import com.studio24mm.dto.response.LoginResponse;
import com.studio24mm.dto.response.UserResponse;
import com.studio24mm.entity.StaffProfile;
import com.studio24mm.entity.User;
import com.studio24mm.enums.RoleType;
import com.studio24mm.mapper.UserMapper;
import com.studio24mm.repository.StaffProfileRepository;
import com.studio24mm.repository.UserRepository;
import com.studio24mm.security.JwtService;
import com.studio24mm.service.interfaces.AuthService;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class AuthServiceImpl implements AuthService {

    private static final PhoneNumberUtil PHONE_NUMBERS = PhoneNumberUtil.getInstance();
    private static final Pattern PHONE_INPUT = Pattern.compile("\\+?[0-9(). -]+");

    private final UserRepository userRepository;
    private final StaffProfileRepository staffProfileRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String dummyPasswordHash;

    public AuthServiceImpl(
            UserRepository userRepository,
            StaffProfileRepository staffProfileRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.staffProfileRepository = staffProfileRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.dummyPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        return userMapper.toResponse(createAccount(request, RoleType.CUSTOMER));
    }

    @Override
    @Transactional
    public UserResponse createStaff(RegisterRequest request) {
        User user = createAccount(request, RoleType.STAFF);
        staffProfileRepository.save(StaffProfile.create(user));
        return userMapper.toResponse(user);
    }

    private User createAccount(RegisterRequest request, RoleType role) {
        String email = normalizeEmail(request.getEmail());
        if (email.length() > 254) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid email address.");
        }
        String phone = normalizePhone(request.getPhone())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid phone number."));
        User user = User.createAccount(
                request.getFullName().strip(),
                request.getGender(),
                request.getDob(),
                email,
                phone,
                request.getAddress(),
                passwordEncoder.encode(request.getPassword()),
                role);
        try {
            return userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            if (e.getCause() instanceof ConstraintViolationException violation
                    && ("uk_users_email".equals(violation.getConstraintName())
                    || "uk_users_phone".equals(violation.getConstraintName()))) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or phone number is already in use.");
            }
            throw e;
        }
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        String identifier = request.getIdentifier().strip();
        Optional<User> account = identifier.contains("@")
                ? userRepository.findByEmail(normalizeEmail(identifier))
                : normalizePhone(identifier).flatMap(userRepository::findByPhone);
        String hash = account.map(User::getPasswordHash).orElse(dummyPasswordHash);
        boolean passwordMatches = passwordEncoder.matches(request.getPassword(), hash);
        if (!passwordMatches || account.filter(User::isEnabled).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email, phone number or password.");
        }

        User user = account.orElseThrow();
        Jwt token = jwtService.issueAccessToken(user.getId());
        long expiresIn = Duration.between(token.getIssuedAt(), token.getExpiresAt()).toSeconds();
        return new LoginResponse(token.getTokenValue(), expiresIn, userMapper.toResponse(user));
    }

    private static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private static Optional<String> normalizePhone(String input) {
        String candidate = input.strip();
        if (!PHONE_INPUT.matcher(candidate).matches()) {
            return Optional.empty();
        }

        try {
            var phone = PHONE_NUMBERS.parse(candidate, "VN");
            if (PHONE_NUMBERS.isValidNumber(phone)) {
                return Optional.of(PHONE_NUMBERS.format(phone, PhoneNumberUtil.PhoneNumberFormat.E164));
            }
        } catch (NumberParseException e) {
            return Optional.empty();
        }
        return Optional.empty();
    }
}
