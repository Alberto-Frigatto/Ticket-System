package com.ticketSystem.infra.security.auth;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import com.ticketSystem.application.port.data.user.UserRepository;
import com.ticketSystem.domain.user.User;
import com.ticketSystem.shared.exception.ResourceNotFound;

@Component
public final class AuthenticatedUserProvider
{
    private final UserRepository userRepository;

    public AuthenticatedUserProvider(UserRepository userRepository)
    {
        this.userRepository = userRepository;
    }

    public User getAuthenticatedUser()
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        Jwt jwt = (Jwt) authentication.getPrincipal();

        String userId = jwt.getSubject();

        return this.userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFound("User", userId));
    }
}
