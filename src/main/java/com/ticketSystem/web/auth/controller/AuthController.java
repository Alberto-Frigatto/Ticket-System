package com.ticketSystem.web.auth.controller;


import jakarta.validation.Valid;

import java.time.Duration;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ticketSystem.application.usecase.auth.login.LoginUseCase;
import com.ticketSystem.domain.user.User;
import com.ticketSystem.infra.security.jwt.JwtTokenGenerator;
import com.ticketSystem.web.auth.request.LoginRequest;
import com.ticketSystem.web.auth.response.LoginResponse;

@RestController
@RequestMapping("/auth")
public final class AuthController
{
    private final LoginUseCase loginUseCase;
    private final JwtTokenGenerator tokenGenerator;
    private final Duration tokenExpiration;

    public AuthController(
        LoginUseCase loginUseCase,
        JwtTokenGenerator tokenGenerator,
        Duration tokenExpiration
    ) {
        this.loginUseCase = loginUseCase;
        this.tokenGenerator = tokenGenerator;
        this.tokenExpiration = tokenExpiration;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request)
    {
        User user = loginUseCase.execute(request.toInput());
        String accessToken = tokenGenerator.generate(user);

        return ResponseEntity.ok(
            LoginResponse.fromAccessToken(
                accessToken,
                tokenExpiration.toSeconds()
            )
        );
    }
}
