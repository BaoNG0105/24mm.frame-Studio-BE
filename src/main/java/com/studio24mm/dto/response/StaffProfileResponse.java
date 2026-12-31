package com.studio24mm.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Thông tin công khai của nhân viên.")
public record StaffProfileResponse(
        UUID id,
        String fullName,
        String avatarUrl,
        String jobTitle,
        String bio,
        String facebookUrl,
        String instagramUrl,
        String tiktokUrl) {
}
