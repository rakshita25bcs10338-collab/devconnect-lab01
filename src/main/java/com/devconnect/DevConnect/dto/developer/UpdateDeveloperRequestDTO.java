package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Body of PUT /api/v1/developers/{id} — FULL replacement.
 *
 * Same fields as create today, but a separate class on purpose: PUT means
 * "this is the whole new state", so an omitted optional field (city, URLs,
 * yearsOfExperience) is CLEARED and an omitted skillIds means "no skills".
 * Keeping it separate lets the two contracts evolve independently.
 */
public record UpdateDeveloperRequestDTO(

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

        String city,

        @DecimalMin(value = "0.0", message = "yearsOfExperience cannot be negative")
        @DecimalMax(value = "60.0", message = "yearsOfExperience cannot exceed 60")
        Double yearsOfExperience,

        @Size(max = 255) String gitHubUrl,
        @Size(max = 255) String linkedInUrl,

        List<Long> skillIds
) {}