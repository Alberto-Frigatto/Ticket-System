package com.ticketSystem.web.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ticketSystem.shared.exception.ResourceNotFound;
import com.ticketSystem.web.TestConfig;
import com.ticketSystem.web.error.ErrorController;
import com.ticketSystem.web.error.ExceptionDefinitionResponse;
import com.ticketSystem.web.util.MockMvcTestHelper;

@WebMvcTest(ErrorController.class)
@Import(TestConfig.class)
class ErrorControllerTest
{
    @Autowired
    MockMvcTestHelper mockMvcTestHelper;

    @Test
    void should_ReturnExceptionDefinition_When_TypeIsKnown() throws Exception
    {
        ExceptionDefinitionResponse expectedResponse =
            ExceptionDefinitionResponse.fromExceptionDefinition(ResourceNotFound.DEFINITION);

        mockMvcTestHelper.perform(get("/errors/resource-not-found"))
            .expect(status().isOk())
            .expectResponse(expectedResponse);
    }

    @Test
    void should_ReturnOkResponse_When_ReadingExceptionDefinitionDirectly()
    {
        ErrorController controller = new ErrorController();

        ResponseEntity<ExceptionDefinitionResponse> response =
            controller.getExceptionDefinition("resource-not-found");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(
            ExceptionDefinitionResponse.fromExceptionDefinition(ResourceNotFound.DEFINITION)
        );
    }

    @Test
    void should_ThrowIllegalArgumentException_When_TypeIsUnknown()
    {
        ErrorController controller = new ErrorController();

        assertThatThrownBy(() -> controller.getExceptionDefinition("unknown-error"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("No exception definition found for type: unknown-error");
    }
}
