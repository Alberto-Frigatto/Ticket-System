package com.ticketSystem.infra.config;

import java.time.Clock;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ticketSystem.infra.bootstrap.properties.InitialAdminProperties;

@Configuration
@EnableConfigurationProperties(InitialAdminProperties.class)
public class ApplicationConfig
{
    @Bean
    public Clock clock()
    {
        return Clock.systemUTC();
    }
}
