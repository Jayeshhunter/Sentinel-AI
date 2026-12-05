package com.sentinelai.project;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    private final ProjectService service;

    public ProjectController(ProjectService service) { this.service = service; }

    @GetMapping
    public List<ProjectView> list() { return service.list().stream().map(ProjectView::from).toList(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectView create(@Valid @RequestBody CreateProject request) {
        return ProjectView.from(service.create(request.name(), request.description()));
    }

    public record CreateProject(@NotBlank @Size(max = 120) String name, @Size(max = 1000) String description) {}
    public record ProjectView(UUID id, String name, String description, Instant createdAt) {
        static ProjectView from(Project project) { return new ProjectView(project.getId(), project.getName(), project.getDescription(), project.getCreatedAt()); }
    }
}
