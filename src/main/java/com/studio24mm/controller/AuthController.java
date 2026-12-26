package com.studio24mm.controller;

import com.studio24mm.dto.request.LoginRequest;
import com.studio24mm.dto.request.RegisterRequest;
import com.studio24mm.dto.response.LoginResponse;
import com.studio24mm.dto.response.UserResponse;
import com.studio24mm.service.interfaces.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Đăng ký và đăng nhập tài khoản Studio.")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Đăng ký tài khoản khách hàng", description = "Tạo tài khoản CUSTOMER với email và số điện thoại chưa được sử dụng.")
    @ApiResponse(responseCode = "201", description = "Tạo tài khoản khách hàng thành công.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Dữ liệu đăng ký không hợp lệ.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Email hoặc số điện thoại đã được sử dụng.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Đăng nhập", description = "Dùng email hoặc số điện thoại để đăng nhập và nhận Bearer JWT.")
    @ApiResponse(responseCode = "200", description = "Đăng nhập thành công.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Dữ liệu yêu cầu không hợp lệ.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "401", description = "Thông tin đăng nhập không hợp lệ hoặc tài khoản đã bị vô hiệu hóa.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(authService.login(request));
    }
}
