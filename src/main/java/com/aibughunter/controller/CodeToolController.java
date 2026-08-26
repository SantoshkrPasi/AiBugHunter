package com.aibughunter.controller;

import com.aibughunter.service.CodeToolService;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/tools")
public class CodeToolController {

    private final CodeToolService codeToolService;

    public CodeToolController(
            CodeToolService codeToolService
    ) {
        this.codeToolService = codeToolService;
    }

    @GetMapping("/file")
    public String readFile(
            @RequestParam String projectId,
            @RequestParam String path
    ) throws IOException {

        return codeToolService.readFile(
                projectId,
                path
        );
    }

    @GetMapping("/search")
    public List<String> searchCode(
            @RequestParam String projectId,
            @RequestParam String keyword
    ) throws IOException {

        return codeToolService.searchCode(
                projectId,
                keyword
        );
    }

    @GetMapping("/pom")
    public String readPom(
            @RequestParam String projectId
    ) throws IOException {

        return codeToolService.readPom(projectId);
    }
}