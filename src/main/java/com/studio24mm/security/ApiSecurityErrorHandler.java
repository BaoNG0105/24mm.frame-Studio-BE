package com.studio24mm.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerMapping;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class ApiSecurityErrorHandler {

    public static final String ERROR_CODE_HEADER = "X-Error-Code";

    private static final Denial ADMIN_REQUIRED =
            new Denial("ADMIN_REQUIRED", "Thao tác này yêu cầu quyền Admin.");

    private final ObjectMapper objectMapper;
    private final BearerTokenAuthenticationEntryPoint entryPoint = new BearerTokenAuthenticationEntryPoint();
    private final BearerTokenAccessDeniedHandler accessDeniedHandler = new BearerTokenAccessDeniedHandler();

    public void unauthenticated(
            HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException {
        entryPoint.commence(request, response, exception);
        writeProblem(request, response, HttpStatus.UNAUTHORIZED, "AUTHENTICATION_REQUIRED", "Cần xác thực",
                "Hãy cung cấp Bearer token hợp lệ để truy cập API.");
    }

    public void forbidden(
            HttpServletRequest request, HttpServletResponse response, AccessDeniedException exception) throws IOException {
        accessDeniedHandler.handle(request, response, exception);
        String route = Objects.toString(request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE), "");
        Denial denial = switch (route) {
            case "/api/users" -> ADMIN_REQUIRED;
            case "/api/users/{userId}" -> HttpMethod.DELETE.matches(request.getMethod())
                    ? ADMIN_REQUIRED
                    : new Denial("ACCOUNT_OWNER_REQUIRED", "Chỉ chủ tài khoản được xem hoặc cập nhật hồ sơ này.");
            case "/api/users/{userId}/status" -> new Denial("ACCOUNT_STATUS_FORBIDDEN",
                    "Chỉ chủ tài khoản hoặc Admin được vô hiệu hóa tài khoản. Chỉ Admin được kích hoạt lại.");
            default -> new Denial("ACCESS_DENIED", "Tài khoản không có quyền thực hiện thao tác này.");
        };
        writeProblem(request, response, HttpStatus.FORBIDDEN, denial.code(), "Không đủ quyền", denial.detail());
    }

    private void writeProblem(HttpServletRequest request, HttpServletResponse response, HttpStatus status,
            String code, String title, String detail) throws IOException {
        response.setHeader(ERROR_CODE_HEADER, code);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(), Map.of(
                "type", "about:blank",
                "title", title,
                "status", status.value(),
                "detail", detail,
                "instance", request.getRequestURI(),
                "code", code));
    }

    private record Denial(String code, String detail) {
    }
}
