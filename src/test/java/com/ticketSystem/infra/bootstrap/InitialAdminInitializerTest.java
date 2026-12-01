
package com.ticketSystem.infra.bootstrap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.DefaultApplicationArguments;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ticketSystem.application.port.data.user.UserRepository;
import com.ticketSystem.application.usecase.user.create.CreateUserInput;
import com.ticketSystem.application.usecase.user.create.CreateUserUseCase;
import com.ticketSystem.domain.user.Department;
import com.ticketSystem.domain.user.Role;
import com.ticketSystem.infra.bootstrap.properties.InitialAdminProperties;

public class InitialAdminInitializerTest
{
    @Mock UserRepository userRepository;
    @Mock CreateUserUseCase createUserUseCase;

    InitialAdminInitializer initializer;
    InitialAdminProperties properties;

    @BeforeEach
    void setup()
    {
        MockitoAnnotations.openMocks(this);

        properties = new InitialAdminProperties(
            "Administrator",
            "admin@example.com",
            "admin-password",
            Department.IT
        );

        initializer = new InitialAdminInitializer(
            properties,
            userRepository,
            createUserUseCase
        );
    }

    @Test
    void should_CreateAdmin_When_NoAdminExists()
    {
        when(userRepository.existsAdmin()).thenReturn(false);

        initializer.run(new DefaultApplicationArguments(new String[0]));

        verify(userRepository).existsAdmin();
        verify(createUserUseCase).execute(
            new CreateUserInput(
                "Administrator",
                "admin@example.com",
                "admin-password",
                Role.ADMIN,
                Department.IT,
                null
            )
        );
    }

    @Test
    void should_NotCreateAdmin_When_AdminAlreadyExists()
    {
        when(userRepository.existsAdmin()).thenReturn(true);

        initializer.run(new DefaultApplicationArguments(new String[0]));

        verify(userRepository).existsAdmin();
        verify(createUserUseCase, never()).execute(any(CreateUserInput.class));
    }
}
