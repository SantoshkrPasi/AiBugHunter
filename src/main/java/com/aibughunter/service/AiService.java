package com.aibughunter.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AiService {

    private final ChatClient chatClient;
    private final SyncMcpToolCallbackProvider mcpTools;

    public AiService(
            ChatClient.Builder chatClientBuilder,
            SyncMcpToolCallbackProvider mcpTools
    ) {
        this.chatClient = chatClientBuilder.build();
        this.mcpTools = mcpTools;
    }

    public String ask(String message) {

        return chatClient
                .prompt()
                .user("""
                        You are AI Bug Hunter.

                        You analyze Java and Spring Boot projects.

                        Use the available project tools whenever
                        source-code information is required.

                        Never invent project code.
                        Inspect the uploaded project using tools.

                        User request:
                        %s
                        """.formatted(message))
                .options(
                        OpenAiChatOptions.builder()
                                         .extraBody(
                                                 Map.of(
                                                         "include_reasoning",
                                                         false
                                                 )
                                         )
                )
                .tools(mcpTools)
                .call()
                .content();
    }
}