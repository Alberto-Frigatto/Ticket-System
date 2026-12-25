package com.ticketSystem.web.user.controller;

import jakarta.validation.Valid;

import java.net.URI;


import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ticketSystem.application.usecase.user.create.CreateUserUseCase;
import com.ticketSystem.domain.user.User;
import com.ticketSystem.infra.security.auth.AuthenticatedUserProvider;
import com.ticketSystem.web.shared.LocationUri;
import com.ticketSystem.web.user.request.CreateRequesterRequest;
import com.ticketSystem.web.user.request.CreateTechnicianRequest;
import com.ticketSystem.web.user.response.UserResponse;
import org.springframework.web.bind.annotation.GetMapping;


@RestController
@RequestMapping
public final class UserController
{
    private final CreateUserUseCase createUserUseCase;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public UserController(
        CreateUserUseCase createUserUseCase,
        AuthenticatedUserProvider authenticatedUserProvider
    ) {
        this.createUserUseCase = createUserUseCase;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @PostMapping(path = "/requesters")
    public ResponseEntity<UserResponse> createRequester(@Valid @RequestBody CreateRequesterRequest request)
    {
        User user = createUserUseCase.execute(request.toInput());
        URI location = LocationUri.fromCurrentRequest("/{id}", user.getId());

        return ResponseEntity.created(location).body(UserResponse.fromEntity(user));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping(path = "/technicians")
    public ResponseEntity<UserResponse> createTechnician(@Valid @RequestBody CreateTechnicianRequest request)
    {
        User authenticatedUser = this.authenticatedUserProvider.getAuthenticatedUser();
        User user = createUserUseCase.execute(request.toInput(authenticatedUser.getId()));
        URI location = LocationUri.fromCurrentRequest("/{id}", user.getId());

        return ResponseEntity.created(location).body(UserResponse.fromEntity(user));
    }

    @SecurityRequirement(name = "bearerAuth")
    @GetMapping(path = "/me")
    public ResponseEntity<UserResponse> getAuthenticatedUserInfo()
    {
        User authenticatedUser = this.authenticatedUserProvider.getAuthenticatedUser();

        return ResponseEntity.ok(UserResponse.fromEntity(authenticatedUser));
    }
}
