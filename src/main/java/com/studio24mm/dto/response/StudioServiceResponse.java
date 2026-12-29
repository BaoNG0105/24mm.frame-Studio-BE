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

        @Schema(description = "Giá niêm yết theo đơn vị đồng Việt Nam.")
        long price,

        String note,

        @Schema(description = "Thời lượng dự kiến theo phút.")
        Integer durationMinutes,

        boolean active,
        Instant createdAt,
        Instant updatedAt) {
}
