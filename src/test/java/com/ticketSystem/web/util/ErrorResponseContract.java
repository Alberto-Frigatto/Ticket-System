package com.ticketSystem.web.util;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.springframework.test.web.servlet.ResultMatcher;

public final class ErrorResponseContract
{
    public static ResultMatcher matchesSimpleError()
    {
        return result -> {
            jsonPath("$.title").isString().match(result);
            jsonPath("$.detail").isString().match(result);
            jsonPath("$.type").isString().match(result);
            jsonPath("$.timestamp").isString().match(result);
            jsonPath("$.instance").isString().match(result);
            jsonPath("$.status").isNumber().match(result);
        };
    }

    public static ResultMatcher matchesWithExtensions()
    {
        return result -> {
            jsonPath("$.title").isString().match(result);
            jsonPath("$.detail").isString().match(result);
            jsonPath("$.type").isString().match(result);
            jsonPath("$.timestamp").isString().match(result);
            jsonPath("$.instance").isString().match(result);
            jsonPath("$.status").isNumber().match(result);
            jsonPath("$.extensions").isMap().match(result);
        };
    }
}
