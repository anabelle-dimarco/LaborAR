package com.laborar.identity.service.impl;

import com.laborar.identity.dto.CreateUserRequest;
import com.laborar.identity.dto.LoginRequest;
import com.laborar.identity.dto.TokenResponse;
import com.laborar.identity.dto.UserResponse;
import com.laborar.identity.exception.BusinessException;
import com.laborar.identity.exception.UnauthorizedException;
import com.laborar.identity.model.User;
import com.laborar.identity.repository.UserRepository;
import com.laborar.identity.service.AuthService;
import com.laborar.identity.service.JwtService;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Implementación de autenticación: valida credenciales con BCrypt, emite tokens RS256
 * y renueva el access token a partir de un refresh válido. Capa: service (aplicación).
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtDecoder jwtDecoder;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService,
                           JwtDecoder jwtDecoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtDecoder = jwtDecoder;
    }

    @Override
    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new UnauthorizedException("Credenciales inválidas"));
        if (!user.isActivo()) {
            throw new UnauthorizedException("El usuario está inactivo");
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Credenciales inválidas");
        }
        return buildTokens(user);
    }

    @Override
    @Transactional(readOnly = true)
    public TokenResponse refresh(String refreshToken) {
        Jwt jwt;
        try {
            jwt = jwtDecoder.decode(refreshToken);
        } catch (JwtException e) {
            throw new UnauthorizedException("Refresh token inválido o expirado");
        }
        if (!JwtService.TYPE_REFRESH.equals(jwt.getClaimAsString(JwtService.CLAIM_TOKEN_TYPE))) {
            throw new UnauthorizedException("El token provisto no es un refresh token");
        }
        UUID userId = UUID.fromString(jwt.getSubject());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("El usuario ya no existe"));
        if (!user.isActivo()) {
            throw new UnauthorizedException("El usuario está inactivo");
        }
        return buildTokens(user);
    }

    @Override
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException("Ya existe un usuario con el email " + email);
        }
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setEmployeeId(request.employeeId());
        user.setActivo(true);
        return UserResponse.from(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse currentUser(UUID userId) {
        return userRepository.findById(userId)
                .map(UserResponse::from)
                .orElseThrow(() -> new UnauthorizedException("El usuario ya no existe"));
    }

    private TokenResponse buildTokens(User user) {
        String access = jwtService.issueAccessToken(user);
        String refresh = jwtService.issueRefreshToken(user);
        return new TokenResponse(access, refresh, "Bearer",
                jwtService.getAccessTtlSeconds(), UserResponse.from(user));
    }
}
