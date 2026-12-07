package com.example.ticket_analyzer.controller;

import com.example.ticket_analyzer.LLM.LLMClientService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ChatController
{
    private final LLMClientService llm;

    public ChatController(LLMClientService llm) {
        this.llm = llm;
    }

    @PostMapping("/chat")
    String chat(@RequestBody @Valid ChatRequest req)
    {
        return llm.chat(List.of(new LLMClientService.Message("user", req.message())));
    }
    record ChatRequest(@NotBlank String message){}
}
