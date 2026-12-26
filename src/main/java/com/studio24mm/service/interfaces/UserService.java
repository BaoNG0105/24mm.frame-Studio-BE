package com.studio24mm.service.interfaces;

import com.studio24mm.dto.request.UpdateUserRequest;
import com.studio24mm.dto.response.UserProfileResponse;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.UUID;

public interface UserService {

    @PreAuthorize("hasRole('ADMIN')")
    Page<UserProfileResponse> getUsers(int page, int size);

    @PreAuthorize("#p0.toString() == authentication.name")
    UserProfileResponse getUserById(UUID userId);

    @PreAuthorize("#p0.toString() == authentication.name")
    UserProfileResponse updateUser(UUID userId, UpdateUserRequest request);

    @PreAuthorize("hasRole('ADMIN') or (#p1 == false and #p0.toString() == authentication.name)")
    void updateUserStatus(UUID userId, boolean enabled);

    @PreAuthorize("hasRole('ADMIN')")
    void deleteUser(UUID userId);
}
