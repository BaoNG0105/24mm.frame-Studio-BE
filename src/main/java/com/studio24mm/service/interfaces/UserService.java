package com.studio24mm.service.interfaces;

import com.studio24mm.dto.request.UpdateUserRequest;
import com.studio24mm.dto.response.UserListItemResponse;
import com.studio24mm.dto.response.UserProfileResponse;
import com.studio24mm.enums.RoleType;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface UserService {

    @PreAuthorize("hasRole('ADMIN')")
    Page<UserListItemResponse> getUsers(String search, RoleType role, Boolean enabled, int page, int size);

    @PreAuthorize("#p0.toString() == authentication.name")
    UserProfileResponse getUserById(UUID userId);

    @PreAuthorize("#p0.toString() == authentication.name")
    UserProfileResponse updateUser(UUID userId, UpdateUserRequest request);

    @PreAuthorize("#p0.toString() == authentication.name")
    UserProfileResponse updateAvatar(UUID userId, MultipartFile file);

    @PreAuthorize("#p0.toString() == authentication.name")
    void deleteAvatar(UUID userId);

    @PreAuthorize("hasRole('ADMIN') or (#p1 == false and #p0.toString() == authentication.name)")
    void updateUserStatus(UUID userId, boolean enabled);

    @PreAuthorize("hasRole('ADMIN')")
    void deleteUser(UUID userId);
}
