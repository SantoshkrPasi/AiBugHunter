package com.aibughunter.mcp.tool;

import com.aibughunter.mcp.service.ProjectPathService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
public class CodeMcpTools {

    private final ProjectPathService projectPathService;

    public CodeMcpTools(ProjectPathService projectPathService) {
        this.projectPathService = projectPathService;
    }

    @Tool(
            name = "searchCode",
            description = "Search source code of an uploaded project for a keyword"
    )
    public List<String> searchCode(

            @ToolParam(
                    description = "Unique uploaded project ID"
            )
            String projectId,

            @ToolParam(
                    description = "Code keyword or class name to search for"
            )
            String keyword
    ) {

        Path projectDirectory =
                projectPathService.getProjectDirectory(projectId);

        List<String> matches = new ArrayList<>();

        try (var paths = Files.walk(projectDirectory)) {

            paths
                    .filter(Files::isRegularFile)
                    .filter(this::isSearchableFile)
                    .forEach(path -> {

                        try {

                            List<String> lines =
                                    Files.readAllLines(path);

                            for (int i = 0; i < lines.size(); i++) {

                                String line = lines.get(i);

                                if (line.toLowerCase()
                                        .contains(keyword.toLowerCase())) {

                                    String relativePath =
                                            projectDirectory
                                                    .relativize(path)
                                                    .toString();

                                    matches.add(
                                            relativePath
                                                    + ":"
                                                    + (i + 1)
                                                    + " -> "
                                                    + line.trim()
                                    );
                                }
                            }

                        } catch (IOException ignored) {
                        }
                    });

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Unable to search project",
                    e
            );
        }

        return matches;
    }

    private boolean isSearchableFile(Path path) {

        String filename =
                path.getFileName()
                    .toString()
                    .toLowerCase();

        return filename.endsWith(".java")
                || filename.endsWith(".xml")
                || filename.endsWith(".properties")
                || filename.endsWith(".yml")
                || filename.endsWith(".yaml");
    }
}