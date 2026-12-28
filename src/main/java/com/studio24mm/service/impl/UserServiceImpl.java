package com.studio24mm.service.impl;

import com.studio24mm.dto.request.UpdateUserRequest;
import com.studio24mm.dto.response.UserProfileResponse;
import com.studio24mm.entity.User;
import com.studio24mm.mapper.UserMapper;
import com.studio24mm.repository.UserRepository;
import com.studio24mm.service.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final CloudinaryAvatarStorage avatarStorage;

    @Override
    public Page<UserProfileResponse> getUsers(int page, int size) {
        Sort sort = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.asc("id"));
        return userRepository.findAll(PageRequest.of(page, size, sort)).map(userMapper::toProfileResponse);
    }

    @Override
    public UserProfileResponse getUserById(UUID userId) {
        return userMapper.toProfileResponse(findUser(userId));
    }

    @Override
    @Transactional
    public UserProfileResponse updateUser(UUID userId, UpdateUserRequest request) {
        User user = findUserForUpdate(userId);
        user.updateProfile(
                request.fullName(), request.gender(), request.dob(), request.address());
        return userMapper.toProfileResponse(user);
    }

    @Override
    @Transactional
    public UserProfileResponse updateAvatar(UUID userId, MultipartFile file) {
        User user = findUserForUpdate(userId);
        user.updateAvatar(avatarStorage.upload(userId, file));
        return userMapper.toProfileResponse(user);
    }

    @Override
    @Transactional
    public void updateUserStatus(UUID userId, boolean enabled) {
        findUserForUpdate(userId).updateStatus(enabled);
    }

    @Override
    @Transactional
    public void deleteUser(UUID userId) {
        userRepository.delete(findUserForUpdate(userId));
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));
    }

    private User findUserForUpdate(UUID userId) {
        return userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));
    }
}
