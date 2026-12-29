package com.ticketSystem.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.ticketSystem.web.shared.LocationUri;

class LocationUriTest
{
    @AfterEach
    void tearDown()
    {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void should_BuildUriFromCurrentRequest_When_PathHasNoVariables()
    {
        MockHttpServletRequest request = new MockHttpServletRequest();

        request.setScheme("http");
        request.setServerName("localhost");
        request.setServerPort(8080);
        request.setRequestURI("/tickets");

        RequestContextHolder.setRequestAttributes(
            new ServletRequestAttributes(request)
        );

        URI result = LocationUri.fromCurrentRequest("/{id}", "123");

        assertThat(URI.create("http://localhost:8080/tickets/123")).isEqualTo(result);
    }

    @Test
    void should_ExpandPathVariables_When_PathContainsVariables()
    {
        MockHttpServletRequest request = new MockHttpServletRequest();

        request.setScheme("https");
        request.setServerName("example.com");
        request.setRequestURI("/tickets");

        RequestContextHolder.setRequestAttributes(
            new ServletRequestAttributes(request)
        );

        URI result = LocationUri.fromCurrentRequest(
            "/{ticketId}/comments/{commentId}",
            "ticket-123",
            "comment-456"
        );



        assertThat(URI.create("https://example.com:80/tickets/ticket-123/comments/comment-456"))
            .isEqualTo(result);
    }
}
