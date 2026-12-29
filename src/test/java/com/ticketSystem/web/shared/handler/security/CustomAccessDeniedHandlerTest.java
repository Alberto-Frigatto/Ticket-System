package com.ticketSystem.web.shared.handler.security;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.ticketSystem.application.usecase.user.create.CreateUserUseCase;
import com.ticketSystem.infra.security.auth.AuthenticatedUserProvider;
import com.ticketSystem.web.exception.AuthorizationDenied;
import com.ticketSystem.web.exception.handler.CustomAccessDeniedHandler;
import com.ticketSystem.web.exception.response.ProblemDetailsResponseBuilder;
import com.ticketSystem.web.user.controller.UserController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.time.Clock;

@WebMvcTest(UserController.class)
@Import({
    CustomAccessDeniedHandlerTest.AccessDeniedTestConfig.class,
    CustomAccessDeniedHandler.class,
    ProblemDetailsResponseBuilder.class
})
class CustomAccessDeniedHandlerTest
{
    @TestConfiguration
    static class AccessDeniedTestConfig
    {
        @Bean
        SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            CustomAccessDeniedHandler accessDeniedHandler
        ) throws Exception
        {
            return http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(authorize -> authorize
                    .requestMatchers(HttpMethod.POST, "/technicians").hasRole("ADMIN")
                    .anyRequest().permitAll()
                )
                .exceptionHandling(exception -> exception
                    .accessDeniedHandler(accessDeniedHandler)
                )
                .build();
        }

        @Bean
        Clock clock()
        {
            return Clock.systemUTC();
        }
    }

    @Mock ProblemDetailsResponseBuilder responseBuilder;
    @Mock HttpServletRequest request;
    @Mock HttpServletResponse response;

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    CreateUserUseCase useCase;

    @MockitoBean
    AuthenticatedUserProvider authenticatedUserProvider;

    CustomAccessDeniedHandler handler;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);

        handler = new CustomAccessDeniedHandler(responseBuilder);
    }

    @Test
    void should_WriteAuthorizationDeniedResponse_When_AccessIsDenied() throws Exception
    {
        AccessDeniedException exception = new AccessDeniedException("Access denied.");

        handler.handle(request, response, exception);

        verify(responseBuilder).writeResponse(
            any(AuthorizationDenied.class),
            same(request),
            same(response)
        );

        verifyNoMoreInteractions(responseBuilder);
    }

    @Test
    @WithMockUser(roles = "REQUESTER")
    void should_ReturnAuthorizationDenied_When_UserDoesNotHaveRequiredRole() throws Exception
    {
        mockMvc.perform(post("/technicians")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Jane Doe",
                        "email": "jane@example.com",
                        "password": "Password@123",
                        "department": "IT"
                    }
                    """))
            .andExpect(status().isForbidden())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.title").value("Authorization denied."));
    }
}
