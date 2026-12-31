package com.studio24mm.controller;

import com.studio24mm.dto.request.UpdateStaffProfileRequest;
import com.studio24mm.dto.response.StaffProfileResponse;
import com.studio24mm.service.interfaces.StaffProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
@Tag(name = "Staff", description = "Xem hồ sơ công khai và cập nhật hồ sơ nhân viên.")
@ApiResponse(responseCode = "400", description = "UUID, tham số phân trang hoặc dữ liệu hồ sơ không hợp lệ.",
        content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class)))
public class StaffController {

    private final StaffProfileService staffProfileService;

    @GetMapping
    @Operation(summary = "Xem danh sách nhân viên",
            description = "API công khai. Trả về nhân viên đang hoạt động theo tên. Trang đầu tiên có chỉ số 0.")
    @ApiResponse(responseCode = "200", description = "Trả về danh sách có phân trang.", useReturnTypeSchema = true)
    public PagedModel<StaffProfileResponse> getStaff(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return new PagedModel<>(staffProfileService.getStaff(page, size));
    }

    @GetMapping("/{staffId}")
    @Operation(summary = "Xem chi tiết nhân viên",
            description = "API công khai. Trả về tên, ảnh đại diện, chức vụ, bio và link mạng xã hội.")
    @ApiResponse(responseCode = "200", description = "Trả về hồ sơ công khai.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "Nhân viên không tồn tại hoặc đã bị vô hiệu hóa.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    public StaffProfileResponse getStaffById(@PathVariable("staffId") UUID staffId) {
        return staffProfileService.getStaffById(staffId);
    }

    @PutMapping("/me/profile")
    @Operation(summary = "Cập nhật hồ sơ của tôi",
            description = "Chỉ Staff được cập nhật chức vụ, bio và link mạng xã hội của chính mình. "
                    + "Trường bị bỏ qua hoặc có giá trị null sẽ được xóa.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Trả về hồ sơ đã cập nhật.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "401", description = "Thiếu Bearer token hoặc token không còn hợp lệ.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "403", description = "Tài khoản không có quyền Staff.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    public StaffProfileResponse updateMyProfile(
            @Parameter(hidden = true) Authentication authentication,
            @Valid @RequestBody UpdateStaffProfileRequest request) {
        return staffProfileService.updateProfile(UUID.fromString(authentication.getName()), request);
    }
}
