package com.studio24mm.service.interfaces;

import com.studio24mm.dto.request.LoginRequest;
import com.studio24mm.dto.request.RegisterRequest;
import com.studio24mm.dto.response.LoginResponse;
import com.studio24mm.dto.response.UserResponse;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);
}
