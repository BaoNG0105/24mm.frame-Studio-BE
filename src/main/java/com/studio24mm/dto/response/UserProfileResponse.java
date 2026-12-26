package com.studio24mm.dto.response;

import com.studio24mm.enums.RoleType;

import java.time.LocalDate;
import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        String fullName,
        String gender,
        LocalDate dob,
        String email,
        String phone,
        String address,
        String avatarUrl,
        RoleType role,
        boolean enabled) {
}
