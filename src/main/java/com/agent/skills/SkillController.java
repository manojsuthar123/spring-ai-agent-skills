package com.agent.skills;

import lombok.extern.slf4j.Slf4j;
import org.springaicommunity.agent.tools.ShellTools;
import org.springaicommunity.agent.tools.SkillsTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
public class SkillController {

    private final ChatClient chatClient;

    public SkillController(ChatClient.Builder chatClientBuilder,
                           @Value("${agent.skills.paths}") List<Resource> skillPaths) {
        this.chatClient = chatClientBuilder
                .defaultToolCallbacks(SkillsTool.builder()
                        .addSkillsResources(skillPaths)
                        .build())
                .defaultTools(ShellTools.builder().build())
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(MessageWindowChatMemory.builder().maxMessages(500).build()).build()) // Memory
                .build();
    }

    @GetMapping
    public String chat(@RequestParam String message) {
        log.info("Received chat request: {}", message);
        String response = chatClient.prompt()
                .user(message)
                .advisors(new SimpleLoggerAdvisor())
                .call()
                .content();
        log.info("Returning chat response: {}", response);
        return response;
    }
}
