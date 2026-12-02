package com.marte.server.service;

import com.marte.server.dto.AuthResponse;
import com.marte.server.dto.LoginRequest;
import com.marte.server.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
