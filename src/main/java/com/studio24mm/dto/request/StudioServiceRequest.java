package com.studio24mm.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

public record StudioServiceRequest(
        @NotBlank @Size(max = 120)
        String name,

        @Size(max = 4000)
        String description,

        @Schema(description = "Tối đa 3 URL ảnh. Ảnh đầu tiên là ảnh đại diện.")
        @Size(max = 3)
        List<@NotBlank @Size(max = 2048) @URL(regexp = "(?i)https?://\\S+") String> imageUrls,

        @Schema(description = "Giá niêm yết theo đơn vị đồng Việt Nam.")
        @NotNull @PositiveOrZero
        Long price,

        @Size(max = 1000)
        String note,

        @Schema(description = "Thời lượng dự kiến theo phút.")
        @Positive
        Integer durationMinutes) {

    public StudioServiceRequest {
        imageUrls = imageUrls == null ? List.of() : imageUrls;
    }
}
