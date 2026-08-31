package com.aibughunter.controller;

import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/mcp")
public class McpTestController {

    private final SyncMcpToolCallbackProvider mcpTools;

    public McpTestController(
            SyncMcpToolCallbackProvider mcpTools
    ) {
        this.mcpTools = mcpTools;
    }

    @GetMapping("/tools")
    public List<String> getTools() {

        return Arrays.stream(
                             mcpTools.getToolCallbacks()
                     )
                     .map(tool ->
                             tool.getToolDefinition().name()
                     )
                     .toList();
    }
}