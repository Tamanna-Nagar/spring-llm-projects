package com.example.ticket_analyzer.service;

import com.example.ticket_analyzer.LLM.LLMClientService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ConversationService
{
    private static final int MAX_MESSAGES = 20;
    private final Map<String, List<LLMClientService.Message>> store = new ConcurrentHashMap<>();
    private final LLMClientService llm;

    public ConversationService(LLMClientService client)
    {
        this.llm = client;
    }

    /**
     * That method is the memory part of your chat API.
     * You give it a conversation id and the user's new message, and it returns the AI's answer after remembering earlier messages for that conversation.
     *
     * @param conversationId
     * @param userText
     * @return
     */
    public String chat(String conversationId, String userText)
    {
        var history = store.computeIfAbsent(conversationId, id -> {
            var list = new ArrayList<LLMClientService.Message>();
            list.add(new LLMClientService.Message("system", "You are a concise assistant"));
            return list;
        });

        synchronized (history)
        {
            history.add(new LLMClientService.Message("user", userText));

            while(history.size() > MAX_MESSAGES + 1)
            {
                history.remove(1);
            }

            String answer = llm.chat(List.copyOf(history));
            history.add(new LLMClientService.Message("assistant", answer));
            return answer;
        }
    }
}

/**
 *
 * Why llm.chat(...) ends up in OllamaClient
 *
 * In ConversationService, llm is a field of type LlmClient, which is only an interface. An interface has no code to run, so something must supply a real object.
 *
 * Spring supplies it. OllamaClient is marked @Component and says implements LlmClient. It is the only class of that type, so Spring creates it at startup and passes it into the ConversationService constructor. When you write llm.chat(...), Java runs OllamaClient.chat.
 *
 * That is why we used an interface. Later you can add a GeminiClient and choose between them with configuration, and ConversationService doesn't change.
 *
 */