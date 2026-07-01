package com.flipkart.freshtrack.dto;

import com.flipkart.freshtrack.entity.Role;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public class AuthDtos {
    public record LoginRequest(
            @NotBlank(message = "Username or email is required") String usernameOrEmail,
            @NotBlank(message = "Password is required") String password
    ) {}

    public record LoginResponse(
            String token,
            String tokenType,
            Long userId,
            String username,
            String email,
            Role role,
            List<WarehouseDto> warehouses
    ) {}

    public record CurrentUserResponse(
            Long userId,
            String username,
            String email,
            Role role,
            List<WarehouseDto> warehouses
    ) {}
}
