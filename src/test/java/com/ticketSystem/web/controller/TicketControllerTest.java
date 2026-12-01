package com.ticketSystem.web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.ticketSystem.application.usecase.ticket.assign.AssignTechnicianUseCase;
import com.ticketSystem.application.usecase.ticket.comment.add.AddCommentUseCase;
import com.ticketSystem.application.usecase.ticket.create.CreateTicketInput;
import com.ticketSystem.application.usecase.ticket.create.CreateTicketUseCase;
import com.ticketSystem.application.usecase.ticket.get.GetTicketInput;
import com.ticketSystem.application.usecase.ticket.get.GetTicketUseCase;
import com.ticketSystem.domain.ticket.Ticket;
import com.ticketSystem.domain.user.Department;
import com.ticketSystem.domain.user.Role;
import com.ticketSystem.domain.user.User;
import com.ticketSystem.domain.user.UserBuilder;
import com.ticketSystem.infra.security.auth.AuthenticatedUserProvider;
import com.ticketSystem.shared.exception.ResourceNotFound;
import com.ticketSystem.web.TestConfig;
import com.ticketSystem.web.shared.exception.handler.ExceptionResponseBuilder;
import com.ticketSystem.web.ticket.controller.TicketController;
import com.ticketSystem.web.util.ErrorResponseContract;

@WebMvcTest(TicketController.class)
@Import({
    TestConfig.class,
    ExceptionResponseBuilder.class
})
class TicketControllerTest
{
    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    CreateTicketUseCase createTicketUseCase;

    @MockitoBean
    GetTicketUseCase getTicketUseCase;

    @MockitoBean
    AuthenticatedUserProvider authenticatedUserProvider;

    @MockitoBean
    AddCommentUseCase addCommentUseCase;

    @MockitoBean
    AssignTechnicianUseCase assignTechnicianUseCase;

    User user;

    Ticket ticket;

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

        ticket = mock(Ticket.class);

        when(authenticatedUserProvider.getAuthenticatedUser())
            .thenReturn(user);

        when(ticket.getId())
            .thenReturn("01JTICKET000000000000000000");

        when(ticket.getTitle())
            .thenReturn("Computer not working");

        when(ticket.getDescription())
            .thenReturn("Computer does not turn on.");

        when(ticket.getComments())
            .thenReturn(List.of());
    }

    @Test
    void should_CreateTicket_When_RequestIsValid() throws Exception
    {
        when(createTicketUseCase.execute(any(CreateTicketInput.class)))
            .thenReturn(ticket);

        String request = """
            {
                "title": "Computer not working",
                "description": "Computer does not turn on.",
                "priority": "HIGH",
                "category": "HARDWARE"
            }
            """;

        mockMvc.perform(post("/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isCreated())
            .andExpect(header().string(
                "Location",
                "http://localhost/tickets/01JTICKET000000000000000000"
            ))
            .andExpect(jsonPath("$.id")
                .value("01JTICKET000000000000000000"))
            .andExpect(jsonPath("$.title")
                .value("Computer not working"))
            .andExpect(jsonPath("$.description")
                .value("Computer does not turn on."));

        verify(authenticatedUserProvider)
            .getAuthenticatedUser();

        verify(createTicketUseCase)
            .execute(any(CreateTicketInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_TitleIsBlank() throws Exception
    {
        String request = """
            {
                "title": " ",
                "description": "Computer does not turn on.",
                "priority": "HIGH",
                "category": "HARDWARE"
            }
            """;

        mockMvc.perform(post("/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(ErrorResponseContract.matchesWithExtensions());

        verify(createTicketUseCase, never())
            .execute(any(CreateTicketInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_DescriptionIsBlank() throws Exception
    {
        String request = """
            {
                "title": "Computer not working",
                "description": " ",
                "priority": "HIGH",
                "category": "HARDWARE"
            }
            """;

        mockMvc.perform(post("/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(ErrorResponseContract.matchesWithExtensions());

        verify(createTicketUseCase, never())
            .execute(any(CreateTicketInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_TitleExceedsMaximumLength() throws Exception
    {
        String request = """
            {
                "title": "%s",
                "description": "Computer does not turn on.",
                "priority": "HIGH",
                "category": "HARDWARE"
            }
            """.formatted("a".repeat(101));

        mockMvc.perform(post("/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(ErrorResponseContract.matchesWithExtensions());

        verify(createTicketUseCase, never())
            .execute(any(CreateTicketInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_DescriptionExceedsMaximumLength() throws Exception
    {
        String request = """
            {
                "title": "Computer not working",
                "description": "%s",
                "priority": "HIGH",
                "category": "HARDWARE"
            }
            """.formatted("a".repeat(1001));

        mockMvc.perform(post("/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(ErrorResponseContract.matchesWithExtensions());

        verify(createTicketUseCase, never())
            .execute(any(CreateTicketInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_PriorityIsNull() throws Exception
    {
        String request = """
            {
                "title": "Computer not working",
                "description": "Computer does not turn on.",
                "priority": null,
                "category": "HARDWARE"
            }
            """;

        mockMvc.perform(post("/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(ErrorResponseContract.matchesSimpleError());

        verify(createTicketUseCase, never())
            .execute(any(CreateTicketInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_CategoryIsNull() throws Exception
    {
        String request = """
            {
                "title": "Computer not working",
                "description": "Computer does not turn on.",
                "priority": "HIGH",
                "category": null
            }
            """;

        mockMvc.perform(post("/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(ErrorResponseContract.matchesSimpleError());

        verify(createTicketUseCase, never())
            .execute(any(CreateTicketInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_PriorityIsInvalid() throws Exception
    {
        String request = """
            {
                "title": "Computer not working",
                "description": "Computer does not turn on.",
                "priority": "INVALID",
                "category": "HARDWARE"
            }
            """;

        mockMvc.perform(post("/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(ErrorResponseContract.matchesSimpleError());

        verify(createTicketUseCase, never())
            .execute(any(CreateTicketInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_CategoryIsInvalid() throws Exception
    {
        String request = """
            {
                "title": "Computer not working",
                "description": "Computer does not turn on.",
                "priority": "HIGH",
                "category": "INVALID"
            }
            """;

        mockMvc.perform(post("/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(ErrorResponseContract.matchesSimpleError());

        verify(createTicketUseCase, never())
            .execute(any(CreateTicketInput.class));
    }

    @Test
    void should_GetTicket_When_TicketExists() throws Exception
    {
        when(getTicketUseCase.execute(any(GetTicketInput.class)))
            .thenReturn(ticket);

        mockMvc.perform(get("/tickets/{id}", ticket.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id")
                .value("01JTICKET000000000000000000"))
            .andExpect(jsonPath("$.title")
                .value("Computer not working"))
            .andExpect(jsonPath("$.description")
                .value("Computer does not turn on."));

        verify(authenticatedUserProvider)
            .getAuthenticatedUser();

        verify(getTicketUseCase)
            .execute(any(GetTicketInput.class));
    }

    @Test
    void should_ReturnNotFound_When_TicketDoesNotExist() throws Exception
    {
        when(getTicketUseCase.execute(any(GetTicketInput.class)))
            .thenThrow(new ResourceNotFound("Ticket", "01JTICKET000000000000000000"));

        mockMvc.perform(get("/tickets/{id}", "01JTICKET000000000000000000"))
            .andExpect(status().isNotFound())
            .andExpect(ErrorResponseContract.matchesSimpleError());

        verify(authenticatedUserProvider)
            .getAuthenticatedUser();

        verify(getTicketUseCase)
            .execute(any(GetTicketInput.class));
    }

    @Test
    void should_AddComment_When_RequestIsValid() throws Exception
    {
        when(addCommentUseCase.execute(any()))
            .thenReturn(ticket);

        String request = """
            {
                "content": "I checked the computer and identified a hardware failure."
            }
            """;

        mockMvc.perform(post("/tickets/{id}/comments", ticket.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id")
                .value("01JTICKET000000000000000000"))
            .andExpect(jsonPath("$.title")
                .value("Computer not working"));

        verify(authenticatedUserProvider)
            .getAuthenticatedUser();

        verify(addCommentUseCase)
            .execute(any());
    }

    @Test
    void should_ReturnBadRequest_When_CommentIsBlank() throws Exception
    {
        String request = """
            {
                "content": " "
            }
            """;

        mockMvc.perform(post("/tickets/{id}/comments", ticket.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(ErrorResponseContract.matchesWithExtensions());

        verify(addCommentUseCase, never())
            .execute(any());
    }

    @Test
    void should_AssignTechnician_When_RequestIsValid() throws Exception
    {
        when(assignTechnicianUseCase.execute(any()))
            .thenReturn(ticket);

        mockMvc.perform(put("/tickets/{id}/assignee", ticket.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id")
                .value("01JTICKET000000000000000000"))
            .andExpect(jsonPath("$.title")
                .value("Computer not working"));

        verify(authenticatedUserProvider)
            .getAuthenticatedUser();

        verify(assignTechnicianUseCase)
            .execute(any());
    }

    @Test
    void should_ReturnNotFound_When_AssigningTechnicianToNonexistentTicket() throws Exception
    {
        when(assignTechnicianUseCase.execute(any()))
            .thenThrow(new ResourceNotFound("Ticket", "01JTICKET000000000000000000"));

        mockMvc.perform(put("/tickets/{id}/assignee", "01JTICKET000000000000000000"))
            .andExpect(status().isNotFound())
            .andExpect(ErrorResponseContract.matchesSimpleError());

        verify(authenticatedUserProvider)
            .getAuthenticatedUser();

        verify(assignTechnicianUseCase)
            .execute(any());
    }
}
