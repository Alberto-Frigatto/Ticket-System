package com.ticketSystem.web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.ticketSystem.application.usecase.auth.login.LoginInput;
import com.ticketSystem.application.usecase.auth.login.LoginUseCase;
import com.ticketSystem.application.usecase.auth.login.exception.InvalidCredentials;
import com.ticketSystem.domain.user.Department;
import com.ticketSystem.domain.user.Role;
import com.ticketSystem.domain.user.User;
import com.ticketSystem.domain.user.UserBuilder;
import com.ticketSystem.infra.security.jwt.JwtConfig;
import com.ticketSystem.infra.security.jwt.JwtTokenGenerator;
import com.ticketSystem.web.TestConfig;
import com.ticketSystem.web.auth.AuthController;
import com.ticketSystem.web.auth.LoginRequest;
import com.ticketSystem.web.auth.LoginResponse;
import com.ticketSystem.web.util.ErrorResponseContract;
import com.ticketSystem.web.util.MockMvcTestHelper;

@WebMvcTest(AuthController.class)
@Import({
    TestConfig.class,
    JwtConfig.class
})
public class AuthControllerTest
{
    @Autowired
    MockMvcTestHelper mockMvcTestHelper;

    @MockitoBean
    LoginUseCase useCase;

    @MockitoBean
    JwtTokenGenerator tokenGenerator;

    User user;

    @BeforeEach
    void setUp()
    {
        user = UserBuilder.of()
            .id("01JTEST00000000000000000000")
            .name("John Doe")
            .email("john@example.com")
            .role(Role.REQUESTER)
            .department(Department.IT)
            .build();
    }

    @Test
    void should_LoginSuccessfully_When_CredentialsAreValid() throws Exception
    {
        when(useCase.execute(any(LoginInput.class)))
            .thenReturn(user);

        when(tokenGenerator.generate(user)).thenReturn("generated code");

        LoginRequest requestBody = new LoginRequest(
            "john@example.com",
            "password123"
        );

        LoginResponse expectedResponse = new LoginResponse(
            "generated code",
            "Bearer",
            900
        );

        mockMvcTestHelper.perform(post("/auth/login"), requestBody)
            .expect(status().isOk())
            .expectResponse(expectedResponse);
    }

    @Test
    void should_ReturnUnauthorized_When_CredentialsAreInvalid() throws Exception
    {
        when(useCase.execute(any(LoginInput.class)))
            .thenThrow(new InvalidCredentials());

        LoginRequest requestBody = new LoginRequest(
            "john@example.com",
            "wrongPassword"
        );

        mockMvcTestHelper.perform(post("/auth/login"), requestBody)
            .expect(status().isUnauthorized())
            .expectError(ErrorResponseContract.matchesSimpleError());
    }
}
