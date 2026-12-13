package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Body of PATCH /api/v1/developers/{id} — PARTIAL update.
 *
 * Every field is optional.
 *  - Field omitted        -> left unchanged
 *  - Field sent as null   -> ALSO left unchanged (Jackson can't tell "missing" from "null",
 *                            so null never clears anything. To clear an optional field, use PUT.)
 *  - Field sent as ""/"  " -> 400 Bad Request (blank values are rejected, not stored)
 *  - skillIds sent        -> REPLACES the whole skill list ([] removes all skills)
 */
public record PatchDeveloperRequestDTO(

        @Size(min = 2, max = 100, message = "name must be 2-100 characters")
        String name,

        @Email(message = "email must be a valid email address")
        String email,

        @Size(max = 20, message = "phoneNumber must not exceed 20 characters")
        String phoneNumber,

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