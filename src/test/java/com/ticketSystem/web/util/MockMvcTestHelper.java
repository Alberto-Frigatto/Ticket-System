package com.ticketSystem.web.util;

import tools.jackson.databind.ObjectMapper;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

public final class MockMvcTestHelper
{
    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;

    public MockMvcTestHelper(
        MockMvc mockMvc,
        ObjectMapper objectMapper
    ) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
    }

    public MockMvcTestExecution perform(
        MockHttpServletRequestBuilder request,
        Object requestBody
    ) throws Exception
    {
        request
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(requestBody));

        return new MockMvcTestExecution(
            mockMvc.perform(request).andReturn(),
            objectMapper
        );
    }

    public MockMvcTestExecution perform(
        MockHttpServletRequestBuilder request,
        String requestBody
    ) throws Exception
    {
        request
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody);

        return new MockMvcTestExecution(
            mockMvc.perform(request).andReturn(),
            objectMapper
        );
    }

    public MockMvcTestExecution perform(
        MockHttpServletRequestBuilder request
    ) throws Exception
    {
        return new MockMvcTestExecution(
            mockMvc.perform(request).andReturn(),
            objectMapper
        );
    }
}
