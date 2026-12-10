package com.example.ticket_analyzer.service;

import com.example.ticket_analyzer.LLM.LLMClientService;
import com.example.ticket_analyzer.TicketAnalysis;
import com.example.ticket_analyzer.handler.ModelOutputException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

// Rest Client example

@Service
public class TicketService
{
    private static final Set<String> CATEGORIES = Set.of("billing", "bug", "feature", "other");
    private static final Set<String> PRIORITIES = Set.of("low", "medium", "high");

    private final LLMClientService llm;
    private final JsonMapper mapper;     // inject Spring's own ObjectMapper
    private final String template;         // loaded from prompts/ticket.txt

    public TicketService(@Value("classpath:prompts/ticket.txt") Resource resource, LLMClientService llm, JsonMapper mapper) throws IOException {
        this.template = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
        this.llm = llm;
        this.mapper = mapper;
    }

    public TicketAnalysis analyze(String ticket) {
        String prompt = template.replace("{ticket}", ticket);

        for (int attempt = 1; attempt <= 2; attempt++) {
            String text = attempt == 1 ? prompt : prompt + "\nReply with valid JSON only. No other text.";
            String reply = llm.chat(List.of(new LLMClientService.Message("user", text)));
            try {
                TicketAnalysis result = mapper.readValue(reply, TicketAnalysis.class);
                validate(result);
                return result;
            } catch (JacksonException | IllegalArgumentException e) {
                // fall through and try once more
            }
        }
        throw new ModelOutputException("The model returned invalid output twice");
    }

    private void validate(TicketAnalysis r) {
        if (!CATEGORIES.contains(r.category()) || !PRIORITIES.contains(r.priority())
                || r.summary() == null || r.summary().isBlank() || r.suggestedReply() == null || r.suggestedReply().isBlank()) {
            throw new IllegalArgumentException("invalid fields");
        }
    }

    String buildPrompt(String ticket)
    {
        return template.replace("{ticket}", ticket);
    }

}
