package com.studio24mm.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record StudioServiceResponse(
        UUID id,
        String name,
        String description,

        @Schema(description = "Danh sách URL ảnh theo thứ tự hiển thị. Ảnh đầu tiên là ảnh đại diện.")
        List<String> imageUrls,

        @Schema(description = "Giá dự kiến theo VND. Giá trị null nghĩa là chưa có giá dự kiến.")
        Long price,

        String note,

        boolean active,
        Instant createdAt,
        Instant updatedAt) {
}
