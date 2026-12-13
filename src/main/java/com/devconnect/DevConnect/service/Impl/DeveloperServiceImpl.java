package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillService skillService;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillService skillService) {
        this.developerRepository = developerRepository;
        this.skillService = skillService;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll(Sort.by("developerId"))
                .stream()
                .map(DeveloperMapper::toResponse)
                .toList();
    }

    @Override
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        return DeveloperMapper.toResponse(findDeveloperOrThrow(developerId));
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Query parameter 'skill' must not be blank");
        }
        return developerRepository.findDevelopersBySkill(skill.trim())
                .stream()
                .map(DeveloperMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO request) {
        String email = normalizeEmail(request.email());
        String phone = request.phoneNumber().trim();
        String gitHub = blankToNull(request.gitHubUrl());
        String linkedIn = blankToNull(request.linkedInUrl());

        ensureNoDuplicates(null, email, phone, gitHub, linkedIn);

        Developer developer = new Developer();
        developer.setName(request.name().trim());
        developer.setEmail(email);
        developer.setPhoneNumber(phone);
        developer.setBio(request.bio().trim());
        developer.setCity(blankToNull(request.city()));
        developer.setYearsOfExperience(request.yearsOfExperience());
        developer.setGithubInURL(gitHub);
        developer.setLinkedInURL(linkedIn);
        developer.setSkills(skillService.resolveSkills(request.skillIds()));

        Developer saved = developerRepository.save(developer);
        return DeveloperMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {
        Developer developer = findDeveloperOrThrow(developerId);

        String email = normalizeEmail(request.email());
        String phone = request.phoneNumber().trim();
        String gitHub = blankToNull(request.gitHubUrl());
        String linkedIn = blankToNull(request.linkedInUrl());

        ensureNoDuplicates(developerId, email, phone, gitHub, linkedIn);

        developer.setName(request.name().trim());
        developer.setEmail(email);
        developer.setPhoneNumber(phone);
        developer.setBio(request.bio().trim());
        developer.setCity(blankToNull(request.city()));
        developer.setYearsOfExperience(request.yearsOfExperience());
        developer.setGithubInURL(gitHub);
        developer.setLinkedInURL(linkedIn);
        developer.setSkills(skillService.resolveSkills(request.skillIds()));
        developer.setUpdatedAt(LocalDateTime.now());

        return DeveloperMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer developer = findDeveloperOrThrow(developerId);

        String email = request.email() == null ? null : normalizeEmail(requireNotBlank(request.email(), "email"));
        String phone = request.phoneNumber() == null ? null : requireNotBlank(request.phoneNumber(), "phoneNumber");
        String gitHub = request.gitHubUrl() == null ? null : requireNotBlank(request.gitHubUrl(), "gitHubUrl");
        String linkedIn = request.linkedInUrl() == null ? null : requireNotBlank(request.linkedInUrl(), "linkedInUrl");

        ensureNoDuplicates(developerId, email, phone, gitHub, linkedIn);

        if (request.name() != null) developer.setName(requireNotBlank(request.name(), "name"));
        if (email != null) developer.setEmail(email);
        if (phone != null) developer.setPhoneNumber(phone);
        if (request.bio() != null) developer.setBio(requireNotBlank(request.bio(), "bio"));
        if (request.city() != null) developer.setCity(requireNotBlank(request.city(), "city"));
        if (request.yearsOfExperience() != null) developer.setYearsOfExperience(request.yearsOfExperience());
        if (gitHub != null) developer.setGithubInURL(gitHub);
        if (linkedIn != null) developer.setLinkedInURL(linkedIn);
        if (request.skillIds() != null) developer.setSkills(skillService.resolveSkills(request.skillIds()));
        developer.setUpdatedAt(LocalDateTime.now());

        return DeveloperMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + developerId));
    }

    private void ensureNoDuplicates(Long selfId, String email, String phone, String gitHub, String linkedIn) {
        if (email != null && isTakenByOther(developerRepository.findByEmailIgnoreCase(email), selfId)) {
            throw new DuplicateResourceException("A developer with email '" + email + "' already exists");
        }
        if (phone != null && isTakenByOther(developerRepository.findByPhoneNumber(phone), selfId)) {
            throw new DuplicateResourceException("A developer with phone number '" + phone + "' already exists");
        }
        if (gitHub != null && isTakenByOther(developerRepository.findByGithubInURL(gitHub), selfId)) {
            throw new DuplicateResourceException("A developer with GitHub URL '" + gitHub + "' already exists");
        }
        if (linkedIn != null && isTakenByOther(developerRepository.findByLinkedInURL(linkedIn), selfId)) {
            throw new DuplicateResourceException("A developer with LinkedIn URL '" + linkedIn + "' already exists");
        }
    }

    private boolean isTakenByOther(Optional<Developer> existing, Long selfId) {
        return existing.isPresent() && !existing.get().getDeveloperId().equals(selfId);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private String requireNotBlank(String value, String field) {
        if (value.isBlank()) {
            throw new BadRequestException(field + " must not be blank");
        }
        return value.trim();
    }
}
