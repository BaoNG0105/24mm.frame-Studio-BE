package com.studio24mm.dto.response;

import com.studio24mm.enums.RoleType;

import java.util.UUID;

public record UserListItemResponse(
        UUID id,
        String fullName,
        String email,
        String phone,
        String avatarUrl,
        RoleType role,
        boolean enabled) {
}
