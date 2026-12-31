package com.studio24mm.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record UpdateStaffProfileRequest(
        @Schema(description = "Chức vụ hiển thị trong studio.", example = "Nhiếp ảnh gia")
        @Size(max = 120)
        String jobTitle,

        @Schema(description = "Tiểu sử công khai của nhân viên.")
        @Size(max = 2000)
        String bio,

        @Schema(description = "URL hồ sơ Facebook.")
        @Size(max = 2048)
        @URL(regexp = "(?i)https?://\\S+")
        String facebookUrl,

        @Schema(description = "URL hồ sơ Instagram.")
        @Size(max = 2048)
        @URL(regexp = "(?i)https?://\\S+")
        String instagramUrl,

        @Schema(description = "URL hồ sơ TikTok.")
        @Size(max = 2048)
        @URL(regexp = "(?i)https?://\\S+")
        String tiktokUrl) {
}
