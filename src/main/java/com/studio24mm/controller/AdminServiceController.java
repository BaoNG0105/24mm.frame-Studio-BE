package com.studio24mm.controller;

import com.studio24mm.dto.request.StudioServiceRequest;
import com.studio24mm.dto.request.UpdateStudioServiceStatusRequest;
import com.studio24mm.dto.response.StudioServiceResponse;
import com.studio24mm.service.interfaces.ServiceCatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Encoding;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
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
            description = "Chỉ Admin được truy cập. Tìm theo tên hoặc mô tả và lọc tùy chọn theo trạng thái "
                    + "hiển thị hoặc khoảng giá VND. Nếu bỏ qua active, danh sách bao gồm cả dịch vụ đã ẩn.")
    @ApiResponse(responseCode = "200", description = "Trả về danh sách dịch vụ có phân trang.", useReturnTypeSchema = true)
    public PagedModel<StudioServiceResponse> getAllServices(
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "active", required = false) Boolean active,
            @RequestParam(name = "minPrice", required = false) @PositiveOrZero Long minPrice,
            @RequestParam(name = "maxPrice", required = false) @PositiveOrZero Long maxPrice,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return new PagedModel<>(
                serviceCatalogService.getAllServices(search, active, minPrice, maxPrice, page, size));
    }

    @GetMapping("/{serviceId}")
    @Operation(summary = "Xem chi tiết dịch vụ dành cho Admin",
            description = "Chỉ Admin được truy cập. Có thể xem cả dịch vụ đã ẩn.")
    @ApiResponse(responseCode = "200", description = "Trả về thông tin dịch vụ.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "Không tìm thấy dịch vụ.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    public StudioServiceResponse getService(@PathVariable("serviceId") UUID serviceId) {
        return serviceCatalogService.getServiceForAdmin(serviceId);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Tạo dịch vụ",
            description = "Chỉ Admin được tạo dịch vụ. Gửi phần service dạng JSON và 1 đến 3 ảnh JPEG, PNG hoặc WebP "
                    + "trong trường files, tối đa 5 MB mỗi ảnh. Dịch vụ mới mặc định được hiển thị.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                            encoding = @Encoding(name = "service", contentType = MediaType.APPLICATION_JSON_VALUE))))
    @ApiResponse(responseCode = "201", description = "Đã tạo dịch vụ cùng URL ảnh.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "413", description = "Ảnh hoặc request vượt giới hạn dung lượng.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "502", description = "Không thể tải ảnh dịch vụ lên Cloudinary.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "Dịch vụ lưu ảnh chưa được cấu hình.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    public StudioServiceResponse createService(
            @Valid @RequestPart("service") StudioServiceRequest request,
            @RequestPart("files") List<MultipartFile> files) {
        return serviceCatalogService.createService(request, files);
    }

    @PutMapping("/{serviceId}")
    @Operation(summary = "Cập nhật dịch vụ",
            description = "Chỉ Admin được cập nhật thông tin. Danh sách ảnh hiện tại được giữ nguyên.")
    @ApiResponse(responseCode = "200", description = "Trả về dịch vụ sau khi cập nhật.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "Không tìm thấy dịch vụ.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    public StudioServiceResponse updateService(
            @PathVariable("serviceId") UUID serviceId,
            @Valid @RequestBody StudioServiceRequest request) {
        return serviceCatalogService.updateService(serviceId, request);
    }

    @PutMapping(value = "/{serviceId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Thay ảnh dịch vụ",
            description = "Chỉ Admin được thay ảnh. Gửi 1 đến 3 ảnh JPEG, PNG hoặc WebP trong trường files, "
                    + "tối đa 5 MB mỗi ảnh. Ảnh đầu tiên là ảnh đại diện.")
    @ApiResponse(responseCode = "200", description = "Trả về dịch vụ có danh sách URL ảnh mới.",
            useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "Không tìm thấy dịch vụ.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "413", description = "Ảnh hoặc request vượt giới hạn dung lượng.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "502", description = "Không thể tải ảnh dịch vụ lên Cloudinary.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "Dịch vụ lưu ảnh chưa được cấu hình.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    public StudioServiceResponse updateServiceImages(
            @PathVariable("serviceId") UUID serviceId,
            @RequestPart("files") List<MultipartFile> files) {
        return serviceCatalogService.updateServiceImages(serviceId, files);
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

    @DeleteMapping("/{serviceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Xóa vĩnh viễn dịch vụ",
            description = "Chỉ Admin được xóa dịch vụ khỏi cơ sở dữ liệu.")
    @ApiResponse(responseCode = "204", description = "Đã xóa dịch vụ.", content = @Content)
    @ApiResponse(responseCode = "404", description = "Không tìm thấy dịch vụ.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    public void deleteService(@PathVariable("serviceId") UUID serviceId) {
        serviceCatalogService.deleteService(serviceId);
    }
}
