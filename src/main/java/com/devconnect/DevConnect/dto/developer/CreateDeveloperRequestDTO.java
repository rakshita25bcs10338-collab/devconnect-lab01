package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Body of POST /api/v1/developers.
 * No id / createdAt / updatedAt here: the server generates those.
 */
public record CreateDeveloperRequestDTO(

        @NotBlank(message = "name is required")
        @Size(min = 2, max = 100, message = "name must be 2-100 characters")
        String name,

        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid email address")
        String email,

        @NotBlank(message = "phoneNumber is required")
        @Size(max = 20, message = "phoneNumber must not exceed 20 characters")
        String phoneNumber,

        @NotBlank(message = "bio is required")
        @Size(max = 2000, message = "bio must not exceed 2000 characters")
        String bio,

        String city,                       // optional

        @DecimalMin(value = "0.0", message = "yearsOfExperience cannot be negative")
        @DecimalMax(value = "60.0", message = "yearsOfExperience cannot exceed 60")
        Double yearsOfExperience,          // optional

        @Size(max = 255) String gitHubUrl, // optional, unique
        @Size(max = 255) String linkedInUrl, // optional, unique

        List<Long> skillIds                // optional; every id must exist
) {}