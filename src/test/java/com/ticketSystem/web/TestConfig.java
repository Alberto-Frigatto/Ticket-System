package com.ticketSystem.web;

import java.time.Clock;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.web.servlet.MockMvc;

import com.ticketSystem.web.exception.handler.CustomAccessDeniedHandler;
import com.ticketSystem.web.exception.response.ProblemDetailsResponseBuilder;
import com.ticketSystem.web.util.MockMvcTestHelper;

import tools.jackson.databind.ObjectMapper;

@TestConfiguration
public class TestConfig
{
    @Bean
    CustomAccessDeniedHandler customAccessDeniedHandler(
        ProblemDetailsResponseBuilder responseBuilder
    ) {
        return new CustomAccessDeniedHandler(responseBuilder);
    }

    @Bean
    SecurityFilterChain securityFilterChain(
        HttpSecurity http,
        CustomAccessDeniedHandler customAccessDeniedHandler
    ) throws Exception
    {
        return http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authorize -> authorize
                .anyRequest().permitAll()
            )
            .exceptionHandling(exception -> exception
                .accessDeniedHandler(customAccessDeniedHandler)
            )
            .build();
    }

    @Bean
    Clock clock()
    {
        return Clock.systemUTC();
    }

    @Bean
    MockMvcTestHelper mockMvcTestHelper(
        MockMvc mockMvc,
        ObjectMapper objectMapper
    ) {
        return new MockMvcTestHelper(mockMvc, objectMapper);
    }

    @Bean
    ProblemDetailsResponseBuilder problemDetailsResponseBuilder(
        Clock clock,
        ObjectMapper objectMapper
    ) {
        return new ProblemDetailsResponseBuilder(clock, objectMapper);
    }
}
