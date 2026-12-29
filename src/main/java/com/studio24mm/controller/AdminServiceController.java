package com.studio24mm.controller;

import com.studio24mm.dto.request.StudioServiceRequest;
import com.studio24mm.dto.request.UpdateStudioServiceStatusRequest;
import com.studio24mm.dto.response.StudioServiceResponse;
import com.studio24mm.service.interfaces.ServiceCatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/services")
@RequiredArgsConstructor
@Tag(name = "Services", description = "Tra cứu và quản lý dịch vụ của Studio.")
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "400", description = "UUID, tham số hoặc dữ liệu yêu cầu không hợp lệ.",
        content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "401", description = "Thiếu Bearer token hoặc token không còn hợp lệ.",
        content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "Chỉ Admin được quản lý dịch vụ.",
        content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class)))
public class AdminServiceController {

    private final ServiceCatalogService serviceCatalogService;

    @GetMapping
    @Operation(summary = "Lấy toàn bộ danh sách dịch vụ",
            description = "Chỉ Admin được truy cập. Danh sách có phân trang và bao gồm dịch vụ đã ẩn.")
    @ApiResponse(responseCode = "200", description = "Trả về danh sách dịch vụ có phân trang.", useReturnTypeSchema = true)
    public PagedModel<StudioServiceResponse> getAllServices(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return new PagedModel<>(serviceCatalogService.getAllServices(page, size));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Tạo dịch vụ",
            description = "Chỉ Admin được tạo dịch vụ. Dịch vụ mới mặc định được hiển thị.")
    @ApiResponse(responseCode = "201", description = "Đã tạo dịch vụ.", useReturnTypeSchema = true)
    public StudioServiceResponse createService(@Valid @RequestBody StudioServiceRequest request) {
        return serviceCatalogService.createService(request);
    }

    @PutMapping("/{serviceId}")
    @Operation(summary = "Cập nhật dịch vụ",
            description = "Chỉ Admin được cập nhật. Bỏ qua imageUrls hoặc gửi danh sách rỗng sẽ xóa các URL ảnh hiện tại.")
    @ApiResponse(responseCode = "200", description = "Trả về dịch vụ sau khi cập nhật.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "Không tìm thấy dịch vụ.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    public StudioServiceResponse updateService(
            @PathVariable("serviceId") UUID serviceId,
            @Valid @RequestBody StudioServiceRequest request) {
        return serviceCatalogService.updateService(serviceId, request);
    }

    @PatchMapping("/{serviceId}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Đổi trạng thái hiển thị dịch vụ",
            description = "Chỉ Admin được thay đổi trạng thái. Dịch vụ bị ẩn vẫn có trong danh sách quản trị.")
    @ApiResponse(responseCode = "204", description = "Đã cập nhật trạng thái dịch vụ.", content = @Content)
    @ApiResponse(responseCode = "404", description = "Không tìm thấy dịch vụ.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    public void updateServiceStatus(
            @PathVariable("serviceId") UUID serviceId,
            @Valid @RequestBody UpdateStudioServiceStatusRequest request) {
        serviceCatalogService.updateServiceStatus(serviceId, request.active());
    }
}
