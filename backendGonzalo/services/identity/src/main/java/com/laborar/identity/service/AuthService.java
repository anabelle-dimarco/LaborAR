package com.laborar.identity.service;

import com.laborar.identity.dto.CreateUserRequest;
import com.laborar.identity.dto.LoginRequest;
import com.laborar.identity.dto.TokenResponse;
import com.laborar.identity.dto.UserResponse;

import java.util.UUID;

/** Casos de uso de autenticación y gestión de usuarios. Capa: service (aplicación). */
public interface AuthService {

    TokenResponse login(LoginRequest request);

    TokenResponse refresh(String refreshToken);

    UserResponse createUser(CreateUserRequest request);

    UserResponse currentUser(UUID userId);
}
