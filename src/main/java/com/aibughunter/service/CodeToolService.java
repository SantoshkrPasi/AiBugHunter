package com.aibughunter.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
public class CodeToolService {

    private final ProjectService projectService;

    public CodeToolService(ProjectService projectService) {
        this.projectService = projectService;
    }

    public String readFile(String projectId, String relativePath) throws IOException {

        Path projectDirectory = projectService.getProjectDirectory(projectId);

        Path filePath = projectDirectory.resolve(relativePath).normalize();

        if(! filePath.startsWith(projectDirectory)) {
            throw new IllegalArgumentException("Invalid file path.");
        }

        if(! Files.exists(filePath)) {
            throw new IllegalArgumentException("File not found: " + relativePath);
        }

        if(! Files.isRegularFile(filePath)) {
            throw new IllegalArgumentException("Path is not a file.");
        }

        return Files.readString(filePath);
    }

    public List<String> searchCode(String projectId, String keyword) throws IOException {

        Path projectDirectory = projectService.getProjectDirectory(projectId);

        List<String> matches = new ArrayList<>();

        try(var paths = Files.walk(projectDirectory)) {

            paths.filter(Files :: isRegularFile).filter(this :: isSearchableFile).forEach(path -> {

                try {

                    List<String> lines = Files.readAllLines(path);

                    for(int i = 0; i < lines.size(); i++) {

                        String line = lines.get(i);

                        if(line.toLowerCase().contains(keyword.toLowerCase())) {

                            String relativePath = projectDirectory.relativize(path).toString();

                            matches.add(relativePath + ":" + (i + 1) + " -> " + line.trim());
                        }
                    }

                } catch(IOException ignored) {
                }
            });
        }

        return matches;
    }

    private boolean isSearchableFile(Path path) {

        String filename = path.getFileName().toString().toLowerCase();

        return filename.endsWith(".java") || filename.endsWith(".xml") || filename.endsWith(
                ".properties") || filename.endsWith(".yml") || filename.endsWith(".yaml") || filename.endsWith(
                ".json") || filename.endsWith(".md");
    }

    public String readPom(String projectId) throws IOException {

        Path projectDirectory = projectService.getProjectDirectory(projectId);

        try(var paths = Files.walk(projectDirectory)) {

            Path pomPath = paths.filter(Files :: isRegularFile)
                                .filter(path -> path.getFileName().toString().equals("pom.xml"))
                                .findFirst()
                                .orElseThrow(() -> new IllegalArgumentException("pom.xml not found."));

            return Files.readString(pomPath);
        }
    }
}