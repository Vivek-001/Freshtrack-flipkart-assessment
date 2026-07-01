package com.flipkart.freshtrack.dto;

import com.flipkart.freshtrack.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public class UserDtos {
    public record CreateUserRequest(
            @NotBlank @Size(max = 80) String username,
            @NotBlank @Email @Size(max = 160) String email,
            @NotBlank @Size(min = 6, max = 80) String password,
            @NotNull Role role,
            List<String> warehouseIds
    ) {}

    public record AssignWarehousesRequest(
            @NotEmpty List<@NotBlank String> warehouseIds
    ) {}

    public record UserResponse(
            Long id,
            String username,
            String email,
            Role role,
            boolean active,
            List<WarehouseDto> warehouses
    ) {}
}
