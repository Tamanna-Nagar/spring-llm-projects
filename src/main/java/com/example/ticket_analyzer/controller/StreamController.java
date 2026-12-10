package com.example.ticket_analyzer.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;


// web client

/**
 * WebClient is the reactive client.
 * It can hand you data piece by piece as it arrives, which is what streaming needs, so the controller returns a Flux<String>.
 * This is why we added spring-boot-starter-webflux.
 * Your app is still a normal servlet (Tomcat) app, and you only use WebClient and Flux inside it.
 */
@RestController
public class StreamController
{
    private final WebClient web = WebClient.create("http://localhost:11434");
    private final ObjectMapper mapper = new ObjectMapper();

    @GetMapping(value="/api/stream", produces= MediaType.TEXT_EVENT_STREAM_VALUE)
    Flux<String> stream(@RequestParam String q)
    {
        var body = Map.of("model", "llama3.2", "stream", true, "messages", List.of(Map.of("role", "user", "content", q)));
        return web.post().uri("api/chat").bodyValue(body).retrieve().bodyToFlux(String.class).map(this::textOf);
    }

    private String textOf(String line)
    {
        System.out.println("RAW: " + line);
        try {
            return mapper.readTree(line).path("message").path("content").asText("");
        } catch (Exception e) {
            System.out.println("PARSE ERROR: " + e);
            return "";
        }
    }
}
