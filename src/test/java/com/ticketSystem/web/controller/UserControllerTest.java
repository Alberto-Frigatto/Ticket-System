package com.ticketSystem.web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;

import com.ticketSystem.application.usecase.user.create.CreateUserInput;
import com.ticketSystem.application.usecase.user.create.CreateUserUseCase;
import com.ticketSystem.domain.user.Department;
import com.ticketSystem.domain.user.Role;
import com.ticketSystem.domain.user.User;
import com.ticketSystem.domain.user.UserBuilder;
import com.ticketSystem.infra.security.auth.AuthenticatedUserProvider;
import com.ticketSystem.web.TestConfig;
import com.ticketSystem.web.user.controller.UserController;
import com.ticketSystem.web.user.request.CreateRequesterRequest;
import com.ticketSystem.web.user.request.CreateTechnicianRequest;
import com.ticketSystem.web.user.response.UserResponse;
import com.ticketSystem.web.util.ErrorResponseContract;
import com.ticketSystem.web.util.MockMvcTestHelper;

@WebMvcTest(UserController.class)
@Import(TestConfig.class)
class UserControllerTest
{
    @Autowired
    MockMvcTestHelper mockMvcTestHelper;

    @MockitoBean
    CreateUserUseCase useCase;

    @MockitoBean
    AuthenticatedUserProvider authenticatedUserProvider;

    User requester;
    User admin;
    User technician;

    @BeforeEach
    void setUp()
    {
        requester = UserBuilder.of()
            .id("01JTEST00000000000000000000")
            .name("John Doe")
            .email("john@example.com")
            .role(Role.REQUESTER)
            .department(Department.IT)
            .build();

        admin = UserBuilder.of()
            .id("01JADMIN0000000000000000000")
            .name("Admin")
            .email("admin@example.com")
            .role(Role.ADMIN)
            .department(Department.IT)
            .build();

        technician = UserBuilder.of()
            .id("01JTECH00000000000000000000")
            .name("Jane Doe")
            .email("jane@example.com")
            .role(Role.TECHNICIAN)
            .department(Department.IT)
            .build();
    }

    @Test
    void should_CreateRequester_When_RequestIsValid() throws Exception
    {
        when(useCase.execute(any(CreateUserInput.class)))
            .thenReturn(requester);

        CreateRequesterRequest requestBody = new CreateRequesterRequest(
            "John Doe",
            "john@example.com",
            "Password@123",
            Department.IT
        );

        UserResponse expectedResponse = UserResponse.fromEntity(requester);

        mockMvcTestHelper.perform(post("/requesters"), requestBody)
            .expect(status().isCreated())
            .expect(header().string(
                "Location",
                "http://localhost/requesters/01JTEST00000000000000000000"
            ))
            .expectResponse(expectedResponse);

        verify(useCase).execute(any(CreateUserInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_NameIsBlank() throws Exception
    {
        CreateRequesterRequest requestBody = new CreateRequesterRequest(
            " ",
            "john@example.com",
            "Password@123",
            Department.IT
        );

        mockMvcTestHelper.perform(post("/requesters"), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesWithExtensions());

        verify(useCase, never())
            .execute(any(CreateUserInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_EmailIsInvalid() throws Exception
    {
        CreateRequesterRequest requestBody = new CreateRequesterRequest(
            "John Doe",
            "invalid-email",
            "Password@123",
            Department.IT
        );

        mockMvcTestHelper.perform(post("/requesters"), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesWithExtensions());

        verify(useCase, never())
            .execute(any(CreateUserInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_PasswordIsBlank() throws Exception
    {
        CreateRequesterRequest requestBody = new CreateRequesterRequest(
            "John Doe",
            "john@example.com",
            " ",
            Department.IT
        );

        mockMvcTestHelper.perform(post("/requesters"), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesWithExtensions());

        verify(useCase, never())
            .execute(any(CreateUserInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_DepartmentIsNull() throws Exception
    {
        CreateRequesterRequest requestBody = new CreateRequesterRequest(
            "John Doe",
            "john@example.com",
            "Password@123",
            null
        );

        mockMvcTestHelper.perform(post("/requesters"), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesWithExtensions());

        verify(useCase, never())
            .execute(any(CreateUserInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_NameExceedsMaximumLength() throws Exception
    {
        CreateRequesterRequest requestBody = new CreateRequesterRequest(
            "%s".formatted("a".repeat(51)),
            "john@example.com",
            "Password@123",
            Department.HR
        );

        mockMvcTestHelper.perform(post("/requesters"), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesWithExtensions());

        verify(useCase, never())
            .execute(any(CreateUserInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_EmailExceedsMaximumLength() throws Exception
    {
        CreateRequesterRequest requestBody = new CreateRequesterRequest(
            "John Doe",
            "%s".formatted("a".repeat(244) + "@test.com"),
            "Password@123",
            Department.IT
        );

        mockMvcTestHelper.perform(post("/requesters"), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesWithExtensions());

        verify(useCase, never())
            .execute(any(CreateUserInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_DepartmentIsInvalid() throws Exception
    {
        String requestBody = """
            {
                "name": "John Doe",
                "email": "john@example.com",
                "password": "Password@123",
                "department": "INVALID"
            }
            """;

        mockMvcTestHelper.perform(post("/requesters"), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesSimpleError());

        verify(useCase, never())
            .execute(any(CreateUserInput.class));
    }

    @Test
    void should_CreateTechnician_When_RequestIsValid() throws Exception
    {
        when(authenticatedUserProvider.getAuthenticatedUser())
            .thenReturn(admin);

        when(useCase.execute(any(CreateUserInput.class)))
            .thenReturn(technician);

        CreateTechnicianRequest requestBody = new CreateTechnicianRequest(
            "Jane Doe",
            "jane@example.com",
            "Password@123",
            Department.IT
        );

        UserResponse expectedResponse = UserResponse.fromEntity(technician);

        mockMvcTestHelper.perform(post("/technicians"), requestBody)
            .expect(status().isCreated())
            .expect(header().string(
                "Location",
                "http://localhost/technicians/01JTECH00000000000000000000"
            ))
            .expectResponse(expectedResponse);

        verify(authenticatedUserProvider).getAuthenticatedUser();
        verify(useCase).execute(any(CreateUserInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_TechnicianEmailIsInvalid() throws Exception
    {
        CreateTechnicianRequest requestBody = new CreateTechnicianRequest(
            "Jane Doe",
            "invalid-email",
            "Password@123",
            Department.IT
        );

        mockMvcTestHelper.perform(post("/technicians"), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesWithExtensions());

        verify(useCase, never()).execute(any(CreateUserInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_TechnicianPasswordIsBlank() throws Exception
    {
        CreateTechnicianRequest requestBody = new CreateTechnicianRequest(
            "Jane Doe",
            "jane@example.com",
            "",
            Department.IT
        );

        mockMvcTestHelper.perform(post("/technicians"), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesWithExtensions());

        verify(useCase, never()).execute(any(CreateUserInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_TechnicianDepartmentIsNull() throws Exception
    {
        CreateTechnicianRequest requestBody = new CreateTechnicianRequest(
            "Jane Doe",
            "jane@example.com",
            "Password@123",
            null
        );

        mockMvcTestHelper.perform(post("/technicians"), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesWithExtensions());

        verify(useCase, never()).execute(any(CreateUserInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_TechnicianNameExceedsMaximumLength() throws Exception
    {
        CreateTechnicianRequest requestBody = new CreateTechnicianRequest(
            "%s".formatted("a".repeat(51)),
            "jane@example.com",
            "Password@123",
            Department.IT
        );

        mockMvcTestHelper.perform(post("/technicians"), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesWithExtensions());

        verify(useCase, never()).execute(any(CreateUserInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_TechnicianDepartmentIsInvalid() throws Exception
    {
        String requestBody = """
            {
                "name": "Jane Doe",
                "email": "jane@example.com",
                "password": "Password@123",
                "department": "INVALID"
            }
            """;

        mockMvcTestHelper.perform(post("/technicians"), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesSimpleError());

        verify(useCase, never()).execute(any(CreateUserInput.class));
    }

    @Test
    void should_ReturnAuthenticatedUser_When_UserIsRequester() throws Exception
    {
        when(authenticatedUserProvider.getAuthenticatedUser())
            .thenReturn(requester);

        UserResponse expectedResponse = UserResponse.fromEntity(requester);

        mockMvcTestHelper.perform(get("/me"))
            .expect(status().isOk())
            .expectResponse(expectedResponse);

        verify(authenticatedUserProvider).getAuthenticatedUser();
    }

    @Test
    void should_ReturnAuthenticatedUser_When_UserIsAdmin() throws Exception
    {
        when(authenticatedUserProvider.getAuthenticatedUser())
            .thenReturn(admin);

        UserResponse expectedResponse = UserResponse.fromEntity(admin);

        mockMvcTestHelper.perform(get("/me"))
            .expect(status().isOk())
            .expectResponse(expectedResponse);

        verify(authenticatedUserProvider).getAuthenticatedUser();
    }

    @Test
    void should_ReturnAuthenticatedUser_When_UserIsTechnician() throws Exception
    {
        when(authenticatedUserProvider.getAuthenticatedUser())
            .thenReturn(technician);

        UserResponse expectedResponse = UserResponse.fromEntity(technician);

        mockMvcTestHelper.perform(get("/me"))
            .expect(status().isOk())
            .expectResponse(expectedResponse);

        verify(authenticatedUserProvider).getAuthenticatedUser();
    }
}
