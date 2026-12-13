package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.ProjectMemberSummaryDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;

import java.util.List;

public final class ProjectMapper {

    private ProjectMapper() {}

    public static ProjectResponseDTO toResponse(Project project) {
        List<ProjectMemberSummaryDTO> members = project.getMembers() == null
                ? List.of()
                : project.getMembers().stream().map(ProjectMapper::toMemberSummary).toList();

        return new ProjectResponseDTO(
                project.getProjectId(),
                project.getTitle(),
                project.getDescription(),
                project.getStatus(),
                DeveloperMapper.toSummary(project.getOwner()),
                SkillMapper.toSummaryList(project.getTechStack()),
                members,
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }

    private static ProjectMemberSummaryDTO toMemberSummary(ProjectMember member) {
        return new ProjectMemberSummaryDTO(
                member.getDeveloper().getDeveloperId(),
                member.getDeveloper().getName(),
                member.getMemberRole(),
                member.getJoinedAt()
        );
    }
}
