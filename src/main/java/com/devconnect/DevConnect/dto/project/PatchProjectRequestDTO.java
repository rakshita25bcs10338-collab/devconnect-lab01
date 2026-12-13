package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Body of PATCH /api/v1/projects/{id}. Omitted or null = unchanged. Blank = 400. */
public record PatchProjectRequestDTO(

        @Size(max = 150, message = "title must not exceed 150 characters")
        String title,

        @Size(max = 2000, message = "description must not exceed 2000 characters")
        String description,

        ProjectStatus status,

        List<Long> skillIds
) {}
