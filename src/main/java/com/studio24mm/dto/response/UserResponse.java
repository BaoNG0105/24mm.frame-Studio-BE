package com.studio24mm.dto.response;

import com.studio24mm.enums.RoleType;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String fullName,
        String email,
        String phone,
        RoleType role) {
}
