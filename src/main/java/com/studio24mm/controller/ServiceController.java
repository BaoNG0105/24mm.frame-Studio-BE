package com.studio24mm.controller;

import com.studio24mm.dto.response.StudioServiceResponse;
import com.studio24mm.service.interfaces.ServiceCatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
@Tag(name = "Services", description = "Tra cứu và quản lý dịch vụ của Studio.")
@ApiResponse(responseCode = "400", description = "UUID hoặc tham số phân trang không hợp lệ.",
        content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class)))
public class ServiceController {

    private final ServiceCatalogService serviceCatalogService;

    @GetMapping
    @Operation(summary = "Lấy danh sách dịch vụ",
            description = "API công khai. Trả về các dịch vụ đang hiển thị, mới nhất trước. Trang đầu tiên có chỉ số 0.")
    @ApiResponse(responseCode = "200", description = "Trả về danh sách dịch vụ có phân trang.", useReturnTypeSchema = true)
    public PagedModel<StudioServiceResponse> getServices(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return new PagedModel<>(serviceCatalogService.getActiveServices(page, size));
    }

    @GetMapping("/{serviceId}")
    @Operation(summary = "Xem chi tiết dịch vụ",
            description = "API công khai. Chỉ trả về dịch vụ đang hiển thị.")
    @ApiResponse(responseCode = "200", description = "Trả về thông tin dịch vụ.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "Dịch vụ không tồn tại hoặc đang bị ẩn.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    public StudioServiceResponse getService(@PathVariable("serviceId") UUID serviceId) {
        return serviceCatalogService.getActiveService(serviceId);
    }
}
