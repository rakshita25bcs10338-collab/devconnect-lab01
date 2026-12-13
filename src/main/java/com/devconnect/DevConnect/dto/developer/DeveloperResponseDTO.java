package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * What the API returns for a developer (single object, and each item of a list).
 * Skills are flat summaries; projects are NOT nested here (use GET /api/v1/projects/developer/{id}),
 * so there is no Developer -> Project -> Developer loop in the JSON.
 */
public record DeveloperResponseDTO(
        Long id,
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        Double yearsOfExperience,
        String gitHubUrl,
        String linkedInUrl,
        List<SkillSummaryDTO> skills,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}