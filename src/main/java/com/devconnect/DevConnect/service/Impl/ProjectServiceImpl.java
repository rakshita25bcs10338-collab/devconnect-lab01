package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillService skillService;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillService skillService) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillService = skillService;
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll(Sort.by("projectId"))
                .stream()
                .map(ProjectMapper::toResponse)
                .toList();
    }

    @Override
    public ProjectResponseDTO getProjectById(Long projectId) {
        return ProjectMapper.toResponse(findProjectOrThrow(projectId));
    }

    @Override
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Query parameter 'skill' must not be blank");
        }
        return projectRepository.findProjectsBySkill(skill.trim())
                .stream()
                .map(ProjectMapper::toResponse)
                .toList();
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id: " + developerId);
        }
        return projectRepository.findProjectsByDeveloperId(developerId)
                .stream()
                .map(ProjectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO addProject(CreateProjectRequestDTO request) {
        Developer owner = developerRepository.findById(request.ownerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Owner developer not found with id: " + request.ownerId()));

        String title = request.title().trim();
        ensureTitleFreeForOwner(owner.getDeveloperId(), title, null);

        Project project = new Project();
        project.setTitle(title);
        project.setDescription(request.description().trim());
        project.setStatus(request.status() != null ? request.status() : ProjectStatus.OPEN);
        project.setOwner(owner);
        project.setTechStack(skillService.resolveSkills(request.skillIds()));

        ProjectMember ownerMembership = new ProjectMember();
        ownerMembership.setDeveloper(owner);
        ownerMembership.setMemberRole(MemberRole.OWNER);
        project.addMember(ownerMembership);

        Project saved = projectRepository.save(project);
        return ProjectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO request) {
        Project project = findProjectOrThrow(projectId);

        String title = request.title().trim();
        ensureTitleFreeForOwner(project.getOwner().getDeveloperId(), title, projectId);

        project.setTitle(title);
        project.setDescription(request.description().trim());
        project.setStatus(request.status());
        project.setTechStack(skillService.resolveSkills(request.skillIds()));
        project.setUpdatedAt(LocalDateTime.now());

        return ProjectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO request) {
        Project project = findProjectOrThrow(projectId);

        if (request.title() != null) {
            String title = requireNotBlank(request.title(), "title");
            ensureTitleFreeForOwner(project.getOwner().getDeveloperId(), title, projectId);
            project.setTitle(title);
        }
        if (request.description() != null) {
            project.setDescription(requireNotBlank(request.description(), "description"));
        }
        if (request.status() != null) {
            project.setStatus(request.status());
        }
        if (request.skillIds() != null) {
            project.setTechStack(skillService.resolveSkills(request.skillIds()));
        }
        project.setUpdatedAt(LocalDateTime.now());

        return ProjectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
    }

    private void ensureTitleFreeForOwner(Long ownerId, String title, Long selfId) {
        boolean takenByOther = projectRepository
                .findByOwner_DeveloperIdAndTitleIgnoreCase(ownerId, title)
                .stream()
                .anyMatch(p -> !p.getProjectId().equals(selfId));
        if (takenByOther) {
            throw new DuplicateResourceException(
                    "Developer " + ownerId + " already owns a project titled '" + title + "'");
        }
    }

    private String requireNotBlank(String value, String field) {
        if (value.isBlank()) {
            throw new BadRequestException(field + " must not be blank");
        }
        return value.trim();
    }
}
