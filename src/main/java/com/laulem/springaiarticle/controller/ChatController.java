package com.laulem.springaiarticle.controller;

import com.laulem.springaiarticle.config.DateTimeTools;
import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/api/v1/chat")
public class ChatController {
    public static final String CURRENT_USER_ID = "a04293b8-85b5-407c-80c4-db8096af665a";
    private static final String SYSTEM_PROMPT = """
            <systemRole>You are an expert in Java software development</systemRole>
            <responseFormatMandatory>You must respond exclusively in Markdown</responseFormatMandatory>
            """;

    private final ChatClient chatClient;
    private final List<McpSyncClient> mcpSyncClient;

    public ChatController(ChatClient.Builder chatClientBuilder, List<McpSyncClient> mcpSyncClient) {
        this.chatClient = chatClientBuilder
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(
                                MessageWindowChatMemory.builder()
                                        .maxMessages(10)
                                        .build())
                        .build())
                .build();
        this.mcpSyncClient = mcpSyncClient;
    }

    @PostMapping
    public String chat(@RequestBody String message) {
        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(SYSTEM_PROMPT);
        return this.chatClient
                .prompt(systemPromptTemplate.create())
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, CURRENT_USER_ID))
                .user(message)
                .call()
                .content();
    }

    @PostMapping("/tools")
    public String chatWithTools(@RequestBody String message) {
        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(SYSTEM_PROMPT);
        return this.chatClient
                .prompt(systemPromptTemplate.create())
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, CURRENT_USER_ID))
                .user(message)
                .tools(new DateTimeTools())
                .call()
                .content();
    }

    @PostMapping("/mcp")
    public String chatWithMcp(@RequestBody String message) {
        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(SYSTEM_PROMPT);
        SyncMcpToolCallbackProvider mcpTools = SyncMcpToolCallbackProvider.builder().mcpClients(mcpSyncClient).build();

        return this.chatClient
                .prompt(systemPromptTemplate.create())
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, CURRENT_USER_ID))
                .user(message)
                .tools(mcpTools)
                .tools(new DateTimeTools())
                .call()
                .content();
    }
}


