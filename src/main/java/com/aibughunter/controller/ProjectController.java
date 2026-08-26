package com.aibughunter.controller;

import com.aibughunter.dto.ProjectUploadResponse;
import com.aibughunter.service.ProjectService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProjectUploadResponse uploadProject(@RequestParam("file") MultipartFile file) throws IOException {

        return projectService.uploadProject(file);
    }
}