package com.studio24mm.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(
        @NotNull(message = "Vui lòng cung cấp trạng thái tài khoản.")
        @Schema(description = "true để kích hoạt, false để vô hiệu hóa.", example = "false")
        Boolean enabled) {
}
