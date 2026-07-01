package com.technova.shop.service;

import com.technova.shop.dto.request.LoginRequest;
import com.technova.shop.dto.request.RegisterRequest;
import com.technova.shop.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
