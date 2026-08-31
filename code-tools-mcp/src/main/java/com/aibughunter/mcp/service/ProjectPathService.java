package com.aibughunter.mcp.service;

import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class ProjectPathService {

    private static final Path PROJECT_ROOT =
            Paths.get(
                    System.getProperty("java.io.tmpdir"),
                    "ai-bug-hunter"
            );

    public Path getProjectDirectory(String projectId) {

        Path projectDirectory =
                PROJECT_ROOT
                        .resolve(projectId)
                        .normalize();

        if (!projectDirectory.startsWith(PROJECT_ROOT)) {
            throw new IllegalArgumentException("Invalid project ID");
        }

        if (!Files.exists(projectDirectory)) {
            throw new IllegalArgumentException(
                    "Project not found: " + projectId
            );
        }

        return projectDirectory;
    }
}