package com.marte.server.service;

import com.marte.server.web.dto.AuthResponse;
import com.marte.server.web.dto.LoginRequest;
import com.marte.server.web.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
