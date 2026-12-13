package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    // GET /api/v1/projects -> 200 + list
    @GetMapping
    public ResponseEntity<List<ProjectResponseDTO>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    // GET /api/v1/projects/{id} -> 200 | 404
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> getProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    // GET /api/v1/projects/search?skill=Java -> 200 + list ([] if no match)
    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectsBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(projectService.getProjectsBySkill(skill));
    }

    // GET /api/v1/projects/developer/{developerId} -> 200 + list | 404 (unknown developer)
    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectsByDeveloperId(@PathVariable Long developerId) {
        return ResponseEntity.ok(projectService.getProjectsByDeveloperId(developerId));
    }

    // POST -> 201 | 400 | 404 (owner/skill) | 409
    @PostMapping
    public ResponseEntity<ProjectResponseDTO> addProject(@Valid @RequestBody CreateProjectRequestDTO request) {
        ProjectResponseDTO created = projectService.addProject(request);
        return ResponseEntity
                .created(URI.create("/api/v1/projects/" + created.id()))
                .body(created);
    }

    // PUT -> 200 | 400 | 404 | 409
    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> replaceProject(@PathVariable Long id,
                                                             @Valid @RequestBody UpdateProjectRequestDTO request) {
        return ResponseEntity.ok(projectService.replaceProject(id, request));
    }

    // PATCH -> 200 | 400 | 404 | 409
    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> updateProject(@PathVariable Long id,
                                                            @Valid @RequestBody PatchProjectRequestDTO request) {
        return ResponseEntity.ok(projectService.updateProject(id, request));
    }
}
