package com.ticketSystem.web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.context.annotation.Import;

import com.ticketSystem.application.usecase.user.create.CreateUserInput;
import com.ticketSystem.application.usecase.user.create.CreateUserUseCase;
import com.ticketSystem.domain.user.Department;
import com.ticketSystem.domain.user.Role;
import com.ticketSystem.domain.user.User;
import com.ticketSystem.domain.user.UserBuilder;
import com.ticketSystem.infra.security.auth.AuthenticatedUserProvider;
import com.ticketSystem.web.TestConfig;
import com.ticketSystem.web.shared.exception.handler.ExceptionResponseBuilder;
import com.ticketSystem.web.user.controller.UserController;
import com.ticketSystem.web.util.ErrorResponseContract;

@WebMvcTest(UserController.class)
@Import({
    TestConfig.class,
    ExceptionResponseBuilder.class
})
class UserControllerTest
{
    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    CreateUserUseCase useCase;

    @MockitoBean
    private AuthenticatedUserProvider authenticatedUserProvider;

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
    void should_CreateRequester_When_RequestIsValid() throws Exception
    {
        when(useCase.execute(any(CreateUserInput.class)))
            .thenReturn(user);

        String request = """
            {
                "name": "John Doe",
                "email": "john@example.com",
                "password": "Password@123",
                "department": "IT"
            }
            """;

        mockMvc.perform(post("/requesters")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isCreated())
            .andExpect(header().string(
                "Location",
                "http://localhost/requesters/01JTEST00000000000000000000"
            ))
            .andExpect(jsonPath("$.id").value(user.getId()))
            .andExpect(jsonPath("$.name").value(user.getName()))
            .andExpect(jsonPath("$.email").value(user.getEmail()))
            .andExpect(jsonPath("$.role").value("REQUESTER"))
            .andExpect(jsonPath("$.department").value("IT"));

        verify(useCase).execute(any(CreateUserInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_NameIsBlank() throws Exception
    {
        String request = """
            {
                "name": " ",
                "email": "john@example.com",
                "password": "Password@123",
                "department": "IT"
            }
            """;

        mockMvc.perform(post("/requesters")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(ErrorResponseContract.matchesWithExtensions());

        verify(useCase, never())
            .execute(any(CreateUserInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_EmailIsInvalid() throws Exception
    {
        String request = """
            {
                "name": "John Doe",
                "email": "invalid-email",
                "password": "Password@123",
                "department": "IT"
            }
            """;

        mockMvc.perform(post("/requesters")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(ErrorResponseContract.matchesWithExtensions());

        verify(useCase, never())
            .execute(any(CreateUserInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_PasswordIsBlank() throws Exception
    {
        String request = """
            {
                "name": "John Doe",
                "email": "john@example.com",
                "password": "",
                "department": "IT"
            }
            """;

        mockMvc.perform(post("/requesters")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(ErrorResponseContract.matchesWithExtensions());

        verify(useCase, never())
            .execute(any(CreateUserInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_DepartmentIsNull() throws Exception
    {
        String request = """
            {
                "name": "John Doe",
                "email": "john@example.com",
                "password": "Password@123",
                "department": null
            }
            """;

        mockMvc.perform(post("/requesters")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(ErrorResponseContract.matchesWithExtensions());

        verify(useCase, never())
            .execute(any(CreateUserInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_NameExceedsMaximumLength() throws Exception
    {
        String request = """
            {
                "name": "%s",
                "email": "john@example.com",
                "password": "Password@123",
                "department": "IT"
            }
            """.formatted("a".repeat(51));

        mockMvc.perform(post("/requesters")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(ErrorResponseContract.matchesWithExtensions());

        verify(useCase, never())
            .execute(any(CreateUserInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_EmailExceedsMaximumLength() throws Exception
    {
        String request = """
            {
                "name": "John Doe",
                "email": "%s",
                "password": "Password@123",
                "department": "IT"
            }
            """.formatted("a".repeat(244) + "@test.com");

        mockMvc.perform(post("/requesters")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(ErrorResponseContract.matchesWithExtensions());

        verify(useCase, never())
            .execute(any(CreateUserInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_DepartmentIsInvalid() throws Exception
    {
        String request = """
            {
                "name": "John Doe",
                "email": "john@example.com",
                "password": "Password@123",
                "department": "INVALID"
            }
            """;

        mockMvc.perform(post("/requesters")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(ErrorResponseContract.matchesSimpleError());

        verify(useCase, never())
            .execute(any(CreateUserInput.class));
    }
}
