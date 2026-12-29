package com.ticketSystem.web.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.ticketSystem.application.usecase.ticket.assign.AssignTechnicianUseCase;
import com.ticketSystem.application.usecase.ticket.comment.add.AddCommentUseCase;
import com.ticketSystem.application.usecase.ticket.create.CreateTicketInput;
import com.ticketSystem.application.usecase.ticket.create.CreateTicketUseCase;
import com.ticketSystem.application.usecase.ticket.get.GetTicketInput;
import com.ticketSystem.application.usecase.ticket.get.GetTicketUseCase;
import com.ticketSystem.application.usecase.ticket.inactivate.InactivateTicketInput;
import com.ticketSystem.application.usecase.ticket.inactivate.InactivateTicketUseCase;
import com.ticketSystem.application.usecase.ticket.reopen.ReopenTicketInput;
import com.ticketSystem.application.usecase.ticket.reopen.ReopenTicketUseCase;
import com.ticketSystem.domain.ticket.Category;
import com.ticketSystem.domain.ticket.Comment;
import com.ticketSystem.domain.ticket.Priority;
import com.ticketSystem.domain.ticket.Status;
import com.ticketSystem.domain.ticket.Ticket;
import com.ticketSystem.domain.ticket.TicketBuilder;
import com.ticketSystem.domain.ticket.exception.TicketCannotBeReopen;
import com.ticketSystem.domain.user.Department;
import com.ticketSystem.domain.user.Role;
import com.ticketSystem.domain.user.User;
import com.ticketSystem.domain.user.UserBuilder;
import com.ticketSystem.infra.security.auth.AuthenticatedUserProvider;
import com.ticketSystem.shared.exception.ResourceNotFound;
import com.ticketSystem.web.TestConfig;
import com.ticketSystem.web.ticket.controller.TicketController;
import com.ticketSystem.web.ticket.request.AddCommentRequest;
import com.ticketSystem.web.ticket.request.CreateTicketRequest;
import com.ticketSystem.web.ticket.response.TicketResponse;
import com.ticketSystem.web.util.ErrorResponseContract;
import com.ticketSystem.web.util.MockMvcTestHelper;

@WebMvcTest(TicketController.class)
@Import(TestConfig.class)
class TicketControllerTest
{
    @Autowired
    MockMvcTestHelper mockMvcTestHelper;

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

    @MockitoBean
    InactivateTicketUseCase inactivateTicketUseCase;

    @MockitoBean
    ReopenTicketUseCase reopenTicketUseCase;

    User requester;
    User technician;

    Clock clock;

    Ticket ticket;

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

        technician = UserBuilder.of()
            .id("01JTECH00000000000000000000")
            .name("Jane Doe")
            .email("jane@example.com")
            .role(Role.TECHNICIAN)
            .department(Department.IT)
            .build();

        when(authenticatedUserProvider.getAuthenticatedUser())
            .thenReturn(requester);

        ticket = TicketBuilder.of()
            .id("01JTICKET000000000000000000")
            .title("Computer not working")
            .description("Computer does not turn on.")
            .status(Status.OPEN)
            .priority(Priority.HIGH)
            .requester(requester)
            .category(Category.SOFTWARE)
            .createdAt(LocalDateTime.of(2026, 11, 30, 10, 00))
            .comments(List.of())
            .build();

        clock = Clock.fixed(
            Instant.parse("2026-12-14T12:00:00Z"),
            ZoneOffset.UTC
        );
    }

    @Test
    void should_CreateTicket_When_RequestIsValid() throws Exception
    {
        when(createTicketUseCase.execute(any(CreateTicketInput.class)))
            .thenReturn(ticket);

        CreateTicketRequest requestBody = new CreateTicketRequest(
            "Computer not working",
            "Computer does not turn on.",
            Priority.HIGH,
            Category.HARDWARE
        );

        TicketResponse expectedResponse = TicketResponse.fromEntity(ticket);

        mockMvcTestHelper.perform(post("/tickets"), requestBody)
            .expect(status().isCreated())
            .expect(header().string(
                "Location",
                "http://localhost/tickets/01JTICKET000000000000000000"
            ))
            .expectResponse(expectedResponse);

        verify(authenticatedUserProvider)
            .getAuthenticatedUser();

        verify(createTicketUseCase)
            .execute(any(CreateTicketInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_TitleIsBlank() throws Exception
    {
        CreateTicketRequest requestBody = new CreateTicketRequest(
            " ",
            "Computer does not turn on.",
            Priority.HIGH,
            Category.HARDWARE
        );

        mockMvcTestHelper.perform(post("/tickets"), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesWithExtensions());

        verify(createTicketUseCase, never())
            .execute(any(CreateTicketInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_DescriptionIsBlank() throws Exception
    {
        CreateTicketRequest requestBody = new CreateTicketRequest(
            "Computer not working",
            " ",
            Priority.HIGH,
            Category.HARDWARE
        );

        mockMvcTestHelper.perform(post("/tickets"), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesWithExtensions());

        verify(createTicketUseCase, never())
            .execute(any(CreateTicketInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_TitleExceedsMaximumLength() throws Exception
    {
        CreateTicketRequest requestBody = new CreateTicketRequest(
            "a".repeat(101),
            "Computer does not turn on.",
            Priority.HIGH,
            Category.HARDWARE
        );

        mockMvcTestHelper.perform(post("/tickets"), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesWithExtensions());

        verify(createTicketUseCase, never())
            .execute(any(CreateTicketInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_DescriptionExceedsMaximumLength() throws Exception
    {
        CreateTicketRequest requestBody = new CreateTicketRequest(
            "Computer not working",
            "a".repeat(1001),
            Priority.HIGH,
            Category.HARDWARE
        );

        mockMvcTestHelper.perform(post("/tickets"), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesWithExtensions());

        verify(createTicketUseCase, never())
            .execute(any(CreateTicketInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_PriorityIsNull() throws Exception
    {
        CreateTicketRequest requestBody = new CreateTicketRequest(
            "Computer not working",
            "Computer does not turn on.",
            null,
            Category.HARDWARE
        );

        mockMvcTestHelper.perform(post("/tickets"), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesWithExtensions());

        verify(createTicketUseCase, never())
            .execute(any(CreateTicketInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_CategoryIsNull() throws Exception
    {
        CreateTicketRequest requestBody = new CreateTicketRequest(
            "Computer not working",
            "Computer does not turn on.",
            Priority.HIGH,
            null
        );

        mockMvcTestHelper.perform(post("/tickets"), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesWithExtensions());

        verify(createTicketUseCase, never())
            .execute(any(CreateTicketInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_PriorityIsInvalid() throws Exception
    {
        String requestBody = """
            {
                "title": "Computer not working",
                "description": "Computer does not turn on.",
                "priority": "INVALID",
                "category": "HARDWARE"
            }
            """;

        mockMvcTestHelper.perform(post("/tickets"), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesSimpleError());

        verify(createTicketUseCase, never())
            .execute(any(CreateTicketInput.class));
    }

    @Test
    void should_ReturnBadRequest_When_CategoryIsInvalid() throws Exception
    {
        String requestBody = """
            {
                "title": "Computer not working",
                "description": "Computer does not turn on.",
                "priority": "HIGH",
                "category": "INVALID"
            }
            """;

        mockMvcTestHelper.perform(post("/tickets"), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesSimpleError());

        verify(createTicketUseCase, never())
            .execute(any(CreateTicketInput.class));
    }

    @Test
    void should_GetTicket_When_TicketExists() throws Exception
    {
        when(getTicketUseCase.execute(any(GetTicketInput.class)))
            .thenReturn(ticket);

        TicketResponse expectedResponse = TicketResponse.fromEntity(ticket);

        mockMvcTestHelper.perform(get("/tickets/{id}", ticket.getId()))
            .expect(status().isOk())
            .expectResponse(expectedResponse);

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

        mockMvcTestHelper.perform(get("/tickets/{id}", "01JTICKET000000000000000000"))
            .expect(status().isNotFound())
            .expectError(ErrorResponseContract.matchesSimpleError());

        verify(authenticatedUserProvider)
            .getAuthenticatedUser();

        verify(getTicketUseCase)
            .execute(any(GetTicketInput.class));
    }

    @Test
    void should_AddComment_When_RequestIsValid() throws Exception
    {
        ticket.addComment(new Comment(
            "01JCOMMENT00000000000000000",
            requester,
            "I checked the computer and identified a hardware failure.",
            LocalDateTime.of(2026, 11, 30, 10, 30)
        ));

        when(addCommentUseCase.execute(any()))
            .thenReturn(ticket);

        AddCommentRequest requestBody = new AddCommentRequest(
            "I checked the computer and identified a hardware failure."
        );

        TicketResponse expectedResponse = TicketResponse.fromEntity(ticket);

        mockMvcTestHelper.perform(post("/tickets/{id}/comments", ticket.getId()), requestBody)
            .expect(status().isOk())
            .expectResponse(expectedResponse);

        verify(authenticatedUserProvider)
            .getAuthenticatedUser();

        verify(addCommentUseCase)
            .execute(any());
    }

    @Test
    void should_ReturnBadRequest_When_CommentIsBlank() throws Exception
    {
        AddCommentRequest requestBody = new AddCommentRequest(" ");

        mockMvcTestHelper.perform(post("/tickets/{id}/comments", ticket.getId()), requestBody)
            .expect(status().isBadRequest())
            .expectError(ErrorResponseContract.matchesWithExtensions());

        verify(addCommentUseCase, never())
            .execute(any());
    }

    @Test
    void should_AssignTechnician_When_RequestIsValid() throws Exception
    {
        ticket.assignTo(technician);

        when(assignTechnicianUseCase.execute(any()))
            .thenReturn(ticket);

        TicketResponse expectedResponse = TicketResponse.fromEntity(ticket);

        mockMvcTestHelper.perform(patch("/tickets/{id}/assignee", ticket.getId()))
            .expect(status().isOk())
            .expectResponse(expectedResponse);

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

        mockMvcTestHelper.perform(patch("/tickets/{id}/assignee", "01JTICKET000000000000000000"))
            .expect(status().isNotFound())
            .expectError(ErrorResponseContract.matchesSimpleError());

        verify(authenticatedUserProvider)
            .getAuthenticatedUser();

        verify(assignTechnicianUseCase)
            .execute(any());
    }

    @Test
    void should_ReopenTicket_When_RequestIsValid() throws Exception
    {
        ticket.assignTo(technician);
        ticket.close(clock);
        ticket.reopen();

        when(reopenTicketUseCase.execute(any(ReopenTicketInput.class)))
            .thenReturn(ticket);

        TicketResponse expectedResponse = TicketResponse.fromEntity(ticket);

        mockMvcTestHelper.perform(patch("/tickets/{id}/reopen", ticket.getId()))
            .expect(status().isOk())
            .expectResponse(expectedResponse);

        ArgumentCaptor<ReopenTicketInput> inputCaptor =
            ArgumentCaptor.forClass(ReopenTicketInput.class);

        verify(authenticatedUserProvider)
            .getAuthenticatedUser();

        verify(reopenTicketUseCase)
            .execute(inputCaptor.capture());

        ReopenTicketInput input = inputCaptor.getValue();

        assertThat(input.authenticatedUser())
            .isSameAs(requester);

        assertThat(input.ticketId())
            .isEqualTo(ticket.getId());
    }

    @Test
    void should_ReturnNotFound_When_ReopeningNonexistentTicket() throws Exception
    {
        when(reopenTicketUseCase.execute(any(ReopenTicketInput.class)))
            .thenThrow(new ResourceNotFound("Ticket", ticket.getId()));

        mockMvcTestHelper.perform(patch("/tickets/{id}/reopen", ticket.getId()))
            .expect(status().isNotFound())
            .expectError(ErrorResponseContract.matchesSimpleError());

        verify(authenticatedUserProvider)
            .getAuthenticatedUser();

        verify(reopenTicketUseCase)
            .execute(any(ReopenTicketInput.class));
    }

    @Test
    void should_ReturnConflict_When_TicketCannotBeReopened() throws Exception
    {
        when(reopenTicketUseCase.execute(any(ReopenTicketInput.class)))
            .thenThrow(new TicketCannotBeReopen());

        mockMvcTestHelper.perform(patch("/tickets/{id}/reopen", ticket.getId()))
            .expect(status().isConflict())
            .expectError(ErrorResponseContract.matchesSimpleError());

        verify(reopenTicketUseCase)
            .execute(any(ReopenTicketInput.class));
    }

    static Stream<Arguments> inactivationEndpoints() {
        return Stream.of(
            Arguments.of("close", Status.CLOSED),
            Arguments.of("cancel", Status.CANCELED),
            Arguments.of("resolve", Status.RESOLVED)
        );
    }

    @ParameterizedTest
    @MethodSource("inactivationEndpoints")
    void should_InactivateTicket_When_RequestIsValid(
        String operation,
        Status expectedStatus
    ) throws Exception {
        switch (operation)
        {
            case "close" -> {
                ticket.assignTo(technician);
                ticket.close(clock);
            }
            case "cancel" -> ticket.cancel(clock);
            case "resolve" -> {
                ticket.assignTo(technician);
                ticket.resolve(clock);
            }
        }

        when(inactivateTicketUseCase.execute(any(InactivateTicketInput.class)))
            .thenReturn(ticket);

        TicketResponse expectedResponse = TicketResponse.fromEntity(ticket);

        mockMvcTestHelper.perform(patch("/tickets/{id}/{operation}", ticket.getId(), operation))
            .expect(status().isOk())
            .expectResponse(expectedResponse);

        ArgumentCaptor<InactivateTicketInput> inputCaptor =
            ArgumentCaptor.forClass(InactivateTicketInput.class);

        verify(authenticatedUserProvider)
            .getAuthenticatedUser();

        verify(inactivateTicketUseCase)
            .execute(inputCaptor.capture());

        InactivateTicketInput input = inputCaptor.getValue();

        assertThat(input.authenticatedUser())
            .isSameAs(requester);

        assertThat(input.ticketId())
            .isEqualTo(ticket.getId());

        assertThat(input.status())
            .isEqualTo(expectedStatus);
    }

    @ParameterizedTest
    @MethodSource("inactivationEndpoints")
    void should_ReturnNotFound_When_TicketDoesNotExist(
        String operation,
        Status expectedStatus
    ) throws Exception {
        when(inactivateTicketUseCase.execute(any(InactivateTicketInput.class)))
            .thenThrow(new ResourceNotFound("Ticket", ticket.getId()));

        mockMvcTestHelper.perform(patch("/tickets/{id}/{operation}", ticket.getId(), operation))
            .expect(status().isNotFound())
            .expectError(ErrorResponseContract.matchesSimpleError());

        verify(authenticatedUserProvider)
            .getAuthenticatedUser();

        verify(inactivateTicketUseCase)
            .execute(any(InactivateTicketInput.class));
    }

}
