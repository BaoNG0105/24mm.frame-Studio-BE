package com.studio24mm.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record StudioServiceRequest(
        @NotBlank @Size(max = 120)
        String name,

        @Size(max = 4000)
        String description,

        @Schema(description = "Giá niêm yết theo đơn vị đồng Việt Nam.")
        @NotNull @PositiveOrZero
        Long price,

        @Size(max = 1000)
        String note) {
}
