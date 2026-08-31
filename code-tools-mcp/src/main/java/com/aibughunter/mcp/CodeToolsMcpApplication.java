package com.aibughunter.mcp;

import com.aibughunter.mcp.tool.CodeMcpTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class CodeToolsMcpApplication {

    public static void main(String[] args) {
        SpringApplication.run(CodeToolsMcpApplication.class, args);
    }

    @Bean
    public ToolCallbackProvider codeTools(
            CodeMcpTools codeMcpTools
    ) {

        return MethodToolCallbackProvider
                .builder()
                .toolObjects(codeMcpTools)
                .build();
    }
}