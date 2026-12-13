package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Body of PUT /api/v1/projects/{id} - FULL replacement. No ownerId; status required. */
public record UpdateProjectRequestDTO(

        @NotBlank(message = "title is required")
        @Size(max = 150, message = "title must not exceed 150 characters")
        String title,

        @NotBlank(message = "description is required")
        @Size(max = 2000, message = "description must not exceed 2000 characters")
        String description,

        @NotNull(message = "status is required")
        ProjectStatus status,

        List<Long> skillIds
) {}
