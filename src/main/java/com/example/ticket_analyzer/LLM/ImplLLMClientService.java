package com.example.ticket_analyzer.LLM;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
public class ImplLLMClientService implements LLMClientService
{
    private final RestClient rest;
    private final String model;

    public ImplLLMClientService(@Value("${llm.base-url}") String baseurl, @Value("${llm.model}") String model)
    {
        var factory = new JdkClientHttpRequestFactory();
        factory.setReadTimeout(Duration.ofSeconds(180));
        this.rest = RestClient.builder().requestFactory(factory).baseUrl(baseurl).build();
        this.model = model;
    }

    public String chat(List<LLMClientService.Message> messages) {
        var body = Map.of("model", model, "stream", false, "messages", messages);

        // ollama API call
        ChatResponse resp = rest.post().uri("api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(ChatResponse.class); // The .body(ChatResponse.class) part turns Ollama's JSON reply into a Java object.
        return resp.message().content();
    }
    record ChatResponse(Message message){}
}


/**
 *
 * Postman
 *   -> ConversationController.chat(...)         receives your HTTP request
 *   -> ConversationService.chat(...)            the method you asked about, handles memory
 *   -> llm.chat(history)                        looks like a normal method call
 *   -> OllamaClient.chat(...)                   THIS is the code that talks to Ollama
 *   -> HTTP POST to http://localhost:11434/api/chat
 *   -> Ollama runs the model and sends back JSON
 *   <- OllamaClient reads message.content from that JSON
 *   <- answer returns back up the chain to Postman
 *
 */