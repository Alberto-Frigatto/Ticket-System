package com.ticketSystem.web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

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
import com.ticketSystem.web.auth.controller.AuthController;
import com.ticketSystem.web.shared.exception.handler.ExceptionResponseBuilder;
import com.ticketSystem.web.util.ErrorResponseContract;

@WebMvcTest(AuthController.class)
@Import({
    TestConfig.class,
    JwtConfig.class,
    ExceptionResponseBuilder.class
})
public class AuthControllerTest
{
    @Autowired
    MockMvc mockMvc;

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

        String request = """
            {
                "email": "john@example.com",
                "password": "password123"
            }
            """;

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isOk())
            .andExpect(content().json("""
                {
                    "accessToken": "generated code",
                    "tokenType": "Bearer",
                    "expiresIn": 900
                }
            """));
    }

    @Test
    void should_ReturnUnauthorized_When_CredentialsAreInvalid() throws Exception
    {
        when(useCase.execute(any(LoginInput.class)))
            .thenThrow(new InvalidCredentials());

        String request = """
            {
                "email": "john@example.com",
                "password": "wrongPassword"
            }
        """;

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isUnauthorized())
            .andExpect(ErrorResponseContract.matchesSimpleError());
    }
}
