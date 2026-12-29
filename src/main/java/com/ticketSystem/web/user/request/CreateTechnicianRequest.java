package com.ticketSystem.web.user.request;

import com.ticketSystem.application.usecase.user.create.CreateUserInput;
import com.ticketSystem.domain.user.Department;
import com.ticketSystem.domain.user.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateTechnicianRequest(
    @NotBlank
    @Size(max = 50)
    String name,

    @NotBlank
    @Size(max = 255)
    @Email
    String email,

    @NotBlank
    @Size(min = 8, max = 255)@Pattern(
        regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s]).+$",
        message = "Password must contain at least one uppercase letter, one lowercase letter, one digit, and one special character."
    )
    String password,

    @NotNull
    Department department
) {
    public CreateUserInput toInput(String authenticatedUser)
    {
        return new CreateUserInput(name, email, password, Role.TECHNICIAN, department, authenticatedUser);
    }
}
