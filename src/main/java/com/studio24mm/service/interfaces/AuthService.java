package com.studio24mm.service.interfaces;

import com.studio24mm.dto.request.LoginRequest;
import com.studio24mm.dto.request.RegisterRequest;
import com.studio24mm.dto.response.LoginResponse;
import com.studio24mm.dto.response.UserResponse;
import org.springframework.security.access.prepost.PreAuthorize;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    @PreAuthorize("hasRole('ADMIN')")
    UserResponse createStaff(RegisterRequest request);

    LoginResponse login(LoginRequest request);
}
