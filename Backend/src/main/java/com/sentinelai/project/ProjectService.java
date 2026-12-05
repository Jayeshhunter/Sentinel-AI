package com.sentinelai.project;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProjectService {
    private final ProjectRepository projects;

    public ProjectService(ProjectRepository projects) { this.projects = projects; }

    public List<Project> list() { return projects.findAll(); }
    public Project get(UUID id) { return projects.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found")); }
    public Project create(String name, String description) { return projects.save(new Project(name.trim(), description == null ? null : description.trim())); }
}
