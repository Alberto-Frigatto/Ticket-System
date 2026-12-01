package com.ticketSystem.web.auth.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import com.ticketSystem.application.usecase.auth.login.LoginInput;

public record LoginRequest(
    @NotBlank
    @Email
    @Size(max = 255)
    String email,

    @NotBlank
    @Size(max = 255)
    String password
) {
    public LoginInput toInput()
    {
        return new LoginInput(email, password);
    }
}
