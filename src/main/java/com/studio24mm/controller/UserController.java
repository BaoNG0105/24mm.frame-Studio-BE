package com.studio24mm.controller;

import com.studio24mm.dto.request.UpdateUserRequest;
import com.studio24mm.dto.request.UpdateUserStatusRequest;
import com.studio24mm.dto.response.UserListItemResponse;
import com.studio24mm.dto.response.UserProfileResponse;
import com.studio24mm.enums.RoleType;
import com.studio24mm.service.interfaces.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Users", description = "Tra cứu hồ sơ, cập nhật thông tin và quản lý trạng thái tài khoản.")
@ApiResponse(responseCode = "400", description = "UUID, tham số hoặc dữ liệu yêu cầu không hợp lệ.",
        content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "401", description = "Thiếu Bearer token hoặc token không còn hợp lệ.",
        content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "Tài khoản không có quyền thực hiện thao tác này.",
        content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class)))
public class UserController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "Lấy danh sách tài khoản",
            description = "Chỉ Admin được truy cập. Tìm theo email, họ tên hoặc số điện thoại và lọc theo "
                    + "vai trò hoặc trạng thái tài khoản. Nếu bỏ qua enabled, danh sách bao gồm cả tài khoản đã bị vô hiệu hóa.")
    @ApiResponse(responseCode = "200", description = "Trả về danh sách tài khoản.", useReturnTypeSchema = true)
    public PagedModel<UserListItemResponse> getUsers(
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "role", required = false) RoleType role,
            @RequestParam(name = "enabled", required = false) Boolean enabled,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return new PagedModel<>(userService.getUsers(search, role, enabled, page, size));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Xem hồ sơ tài khoản",
            description = "Chỉ chủ tài khoản có UUID trùng với userId mới được xem hồ sơ.")
    @ApiResponse(responseCode = "200", description = "Trả về hồ sơ tài khoản.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "Không tìm thấy tài khoản.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    public UserProfileResponse getUserById(@PathVariable("userId") UUID userId) {
        return userService.getUserById(userId);
    }

    @PutMapping("/{userId}")
    @Operation(summary = "Cập nhật hồ sơ tài khoản",
            description = "Chỉ chủ tài khoản được cập nhật. Trường hồ sơ tùy chọn bị bỏ trống sẽ được xóa.")
    @ApiResponse(responseCode = "200", description = "Trả về hồ sơ sau khi cập nhật.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "Không tìm thấy tài khoản.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    public UserProfileResponse updateUser(
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody UpdateUserRequest request) {
        return userService.updateUser(userId, request);
    }

    @PutMapping(value = "/{userId}/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Cập nhật ảnh đại diện",
            description = "Chỉ chủ tài khoản được tải ảnh JPEG, PNG hoặc WebP vào trường file. Giới hạn 5 MB.")
    @ApiResponse(responseCode = "200", description = "Trả về hồ sơ có URL ảnh mới.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "Không tìm thấy tài khoản.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "413", description = "Ảnh vượt quá giới hạn dung lượng.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "502", description = "Không thể tải ảnh lên Cloudinary.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "Dịch vụ lưu ảnh chưa được cấu hình.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    public UserProfileResponse updateAvatar(
            @PathVariable("userId") UUID userId,
            @RequestPart("file") MultipartFile file) {
        return userService.updateAvatar(userId, file);
    }

    @DeleteMapping("/{userId}/avatar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Xóa ảnh đại diện",
            description = "Chỉ chủ tài khoản được xóa ảnh đại diện trên Cloudinary và gỡ ảnh khỏi hồ sơ của mình.")
    @ApiResponse(responseCode = "204", description = "Ảnh đại diện đã được xóa hoặc không còn tồn tại.", content = @Content)
    @ApiResponse(responseCode = "404", description = "Không tìm thấy tài khoản.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "502", description = "Không thể xóa ảnh đại diện trên Cloudinary.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "Dịch vụ lưu ảnh chưa được cấu hình.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    public void deleteAvatar(@PathVariable("userId") UUID userId) {
        userService.deleteAvatar(userId);
    }

    @PatchMapping("/{userId}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Đổi trạng thái tài khoản",
            description = "Chủ tài khoản hoặc Admin có thể vô hiệu hóa. Chỉ Admin có thể kích hoạt lại.")
    @ApiResponse(responseCode = "204", description = "Đã cập nhật trạng thái tài khoản.", content = @Content)
    @ApiResponse(responseCode = "404", description = "Không tìm thấy tài khoản.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    public void updateUserStatus(
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody UpdateUserStatusRequest request) {
        userService.updateUserStatus(userId, request.enabled());
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Xóa vĩnh viễn tài khoản",
            description = "Chỉ Admin được xóa bản ghi tài khoản khỏi cơ sở dữ liệu.")
    @ApiResponse(responseCode = "204", description = "Đã xóa tài khoản.", content = @Content)
    @ApiResponse(responseCode = "404", description = "Không tìm thấy tài khoản.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    public void deleteUser(@PathVariable("userId") UUID userId) {
        userService.deleteUser(userId);
    }
}
