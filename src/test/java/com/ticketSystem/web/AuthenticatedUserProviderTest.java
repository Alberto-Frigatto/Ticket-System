package com.ticketSystem.web;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import com.ticketSystem.application.port.data.user.UserRepository;
import com.ticketSystem.domain.user.Department;
import com.ticketSystem.domain.user.Role;
import com.ticketSystem.domain.user.User;
import com.ticketSystem.domain.user.UserBuilder;
import com.ticketSystem.infra.security.auth.AuthenticatedUserProvider;
import com.ticketSystem.shared.exception.ResourceNotFound;

class AuthenticatedUserProviderTest
{
    private static final String USER_ID = "01JTEST00000000000000000000";

    @Mock
    UserRepository userRepository;

    @Mock
    Authentication authentication;

    AuthenticatedUserProvider provider;

    User user;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);

        provider = new AuthenticatedUserProvider(userRepository);

        user = UserBuilder.of()
            .id(USER_ID)
            .name("John Doe")
            .email("john@example.com")
            .role(Role.REQUESTER)
            .department(Department.IT)
            .build();

        Jwt jwt = Jwt.withTokenValue("token")
            .header("alg", "none")
            .subject(USER_ID)
            .build();

        when(authentication.getPrincipal())
            .thenReturn(jwt);

        SecurityContextHolder.getContext()
            .setAuthentication(authentication);
    }

    @AfterEach
    void tearDown()
    {
        SecurityContextHolder.clearContext();
    }

    @Test
    void should_ReturnAuthenticatedUser_When_UserExists()
    {
        when(userRepository.findById(USER_ID))
            .thenReturn(Optional.of(user));

        User result = provider.getAuthenticatedUser();

        assertSame(user, result);

        verify(userRepository).findById(USER_ID);
    }

    @Test
    void should_Throw_When_UserDoesNotExist()
    {
        when(userRepository.findById(USER_ID))
            .thenReturn(Optional.empty());

        assertThrows(
            ResourceNotFound.class,
            () -> provider.getAuthenticatedUser()
        );

        verify(userRepository).findById(USER_ID);
    }
}
