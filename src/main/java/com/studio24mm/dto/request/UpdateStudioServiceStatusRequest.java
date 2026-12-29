package com.studio24mm.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record UpdateStudioServiceStatusRequest(
        @NotNull
        @Schema(description = "true để hiển thị dịch vụ, false để ẩn dịch vụ.", example = "false")
        Boolean active) {
}
