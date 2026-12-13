package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.model.Developer;

public final class DeveloperMapper {

    private DeveloperMapper() {}

    public static DeveloperResponseDTO toResponse(Developer developer) {
        return new DeveloperResponseDTO(
                developer.getDeveloperId(),
                developer.getName(),
                developer.getEmail(),
                developer.getPhoneNumber(),
                developer.getBio(),
                developer.getCity(),
                developer.getYearsOfExperience(),
                developer.getGithubInURL(),
                developer.getLinkedInURL(),
                SkillMapper.toSummaryList(developer.getSkills()),
                developer.getCreatedAt(),
                developer.getUpdatedAt()
        );
    }

    public static DeveloperSummaryDTO toSummary(Developer developer) {
        return new DeveloperSummaryDTO(
                developer.getDeveloperId(),
                developer.getName(),
                developer.getEmail()
        );
    }
}
