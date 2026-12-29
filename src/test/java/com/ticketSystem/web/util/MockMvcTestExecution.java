package com.ticketSystem.web.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;

import tools.jackson.databind.ObjectMapper;

import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultMatcher;

public final class MockMvcTestExecution
{
    private final MvcResult result;
    private final ObjectMapper objectMapper;

    public MockMvcTestExecution(
        MvcResult result,
        ObjectMapper objectMapper
    ) {
        this.result = result;
        this.objectMapper = objectMapper;
    }

    public MockMvcTestExecution expect(ResultMatcher matcher) throws Exception
    {
        matcher.match(result);
        return this;
    }

    public <T> MockMvcTestExecution expectResponse(T expectedResponse) throws Exception
    {
        Objects.requireNonNull(expectedResponse);

        Class<?> responseType = expectedResponse.getClass();

        Object actualResponse = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            responseType
        );

        assertThat(actualResponse).isEqualTo(expectedResponse);

        return this;
    }

    public MockMvcTestExecution expectError(ResultMatcher errorContract) throws Exception
    {
        errorContract.match(result);
        return this;
    }
}
