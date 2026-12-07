package com.example.ticket_analyzer.LLM;

public interface LLMClientService
{
    String chat(java.util.List<Message> messages);
    record Message(String role, String content) {}
}