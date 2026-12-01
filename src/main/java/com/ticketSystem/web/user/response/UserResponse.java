package com.ticketSystem.web.user.response;

import com.ticketSystem.domain.user.Department;
import com.ticketSystem.domain.user.Role;
import com.ticketSystem.domain.user.User;

public record UserResponse(
    String id,
    String name,
    String email,
    Role role,
    Department department
) {
    public static UserResponse fromEntity(User user)
    {
        return new UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getRole(),
            user.getDepartment()
        );
    }
}
