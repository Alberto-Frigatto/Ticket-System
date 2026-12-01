package com.ticketSystem.infra.bootstrap.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import com.ticketSystem.domain.user.Department;

@ConfigurationProperties(prefix = "app.initial-admin")
public record InitialAdminProperties(
    String name,
    String email,
    String password,
    Department department
) {

}
