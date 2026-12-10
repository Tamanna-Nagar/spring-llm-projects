package com.example.ticket_analyzer.controller;

import com.example.ticket_analyzer.service.ConversationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// Rest client

@RestController
@RequestMapping("/api")
public class ConversationController
{
    private final ConversationService conversations;

    public ConversationController(ConversationService conversations)
    {
        this.conversations = conversations;
    }

    @PostMapping("conversations/chat")
    public Map<String, String> chat(@RequestBody @Valid ConvRequest req)
    {
        String answer = conversations.chat(req.conversationId, req.message());
        return Map.of("answer", answer);
    }
    record ConvRequest(@NotBlank String conversationId, @NotBlank String message){}
}
