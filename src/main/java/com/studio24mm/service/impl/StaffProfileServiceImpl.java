package com.studio24mm.service.impl;

import com.studio24mm.dto.request.UpdateStaffProfileRequest;
import com.studio24mm.dto.response.StaffProfileResponse;
import com.studio24mm.entity.StaffProfile;
import com.studio24mm.entity.User;
import com.studio24mm.enums.RoleType;
import com.studio24mm.repository.StaffProfileRepository;
import com.studio24mm.repository.UserRepository;
import com.studio24mm.service.interfaces.StaffProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StaffProfileServiceImpl implements StaffProfileService {

    private final StaffProfileRepository staffProfileRepository;
    private final UserRepository userRepository;

    @Override
    public Page<StaffProfileResponse> getStaff(int page, int size) {
        return staffProfileRepository.findPublicProfiles(PageRequest.of(page, size));
    }

    @Override
    public StaffProfileResponse getStaffById(UUID staffId) {
        return staffProfileRepository.findPublicProfile(staffId)
                .orElseThrow(StaffProfileServiceImpl::staffNotFound);
    }

    @Override
    @Transactional
    public StaffProfileResponse updateProfile(UUID staffId, UpdateStaffProfileRequest request) {
        User user = userRepository.findByIdForUpdate(staffId)
                .filter(User::isEnabled)
                .filter(account -> account.getRole() == RoleType.STAFF)
                .orElseThrow(StaffProfileServiceImpl::staffNotFound);

        StaffProfile profile = staffProfileRepository.findById(staffId)
                .orElseGet(() -> staffProfileRepository.save(StaffProfile.create(user)));
        profile.updateDetails(request.jobTitle(), request.bio(), request.facebookUrl(),
                request.instagramUrl(), request.tiktokUrl());

        return new StaffProfileResponse(user.getId(), user.getFullName(), user.getAvatarUrl(),
                profile.getJobTitle(), profile.getBio(), profile.getFacebookUrl(),
                profile.getInstagramUrl(), profile.getTiktokUrl());
    }

    private static ResponseStatusException staffNotFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Staff not found.");
    }
}
