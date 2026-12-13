package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;
import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDateTime;
import java.util.List;

public record ProjectResponseDTO(
        Long id,
        String title,
        String description,
        ProjectStatus status,
        DeveloperSummaryDTO owner,
        List<SkillSummaryDTO> techStack,
        List<ProjectMemberSummaryDTO> members,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
