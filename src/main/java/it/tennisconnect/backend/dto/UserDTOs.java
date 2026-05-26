package it.tennisconnect.backend.dto;

import it.tennisconnect.backend.entities.enums.Role;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public final class UserDTOs {
    private UserDTOs() {}

    public record UserResponse(
            UUID id,
            String email,
            String firstName,
            String lastName,
            String profileImageUrl,
            LocalDate registrationDate,
            Role role
    ) {}

    public record UpdateUserRequest(
            @Size(max = 80) String firstName,
            @Size(max = 80) String lastName
    ) {}
}
