package com.autodev.claude;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.MessageParam;
import com.anthropic.models.messages.Model;
import com.autodev.model.BuildResult;

import java.util.ArrayList;
import java.util.List;

public class ClaudeClient {

    private final AnthropicClient client;
    private final List<MessageParam> history = new ArrayList<>();

    public ClaudeClient() {
        this.client = AnthropicOkHttpClient.fromEnv();
    }

    public String analyzeBuild(BuildResult build) {
        history.clear();

        String systemPrompt = buildSystemPrompt(build);

        MessageCreateParams params = MessageCreateParams.builder()
                .model(Model.CLAUDE_SONNET_4_5)
                .maxTokens(1024L)
                .system(systemPrompt)
                .addUserMessage("Analyze this build and tell me what went wrong and how to fix it.")
                .build();

        Message message = client.messages().create(params);
        String response = message.content().get(0).asText().text();

        // Save to history for follow-ups
        history.add(MessageParam.builder()
                .role(MessageParam.Role.USER)
                .content("Analyze this build.")
                .build());
        history.add(MessageParam.builder()
                .role(MessageParam.Role.ASSISTANT)
                .content(response)
                .build());

        return response;
    }

    public String followUp(BuildResult build, String question) {
        history.add(MessageParam.builder()
                .role(MessageParam.Role.USER)
                .content(question)
                .build());

        MessageCreateParams params = MessageCreateParams.builder()
                .model(Model.CLAUDE_SONNET_4_5)
                .maxTokens(1024L)
                .system(buildSystemPrompt(build))
                .messages(history)
                .build();

        Message message = client.messages().create(params);
        String response = message.content().get(0).asText().text();

        history.add(MessageParam.builder()
                .role(MessageParam.Role.ASSISTANT)
                .content(response)
                .build());

        return response;
    }

    private String buildSystemPrompt(BuildResult build) {
        return """
                You are a senior CI/CD engineer and Jenkins expert.
                Analyze the build log below and respond with:
                1. STATUS: one line summary
                2. ROOT CAUSE: what exactly failed and why
                3. FIX: exact steps to resolve it
                4. PREVENTION: how to avoid it next time

                === BUILD LOG ===
                Job: %s | Build: %s | Status: %s

                %s
                === END LOG ===
                """.formatted(build.jobName(), build.buildNumber(), build.status(), build.log());
    }
}