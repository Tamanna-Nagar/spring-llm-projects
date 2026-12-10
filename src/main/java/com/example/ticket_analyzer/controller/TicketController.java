package com.example.ticket_analyzer.controller;

import com.example.ticket_analyzer.TicketAnalysis;
import com.example.ticket_analyzer.service.TicketService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// rest client

/**
 * RestClient is the modern blocking client in Spring MVC.
 * You send the request, wait, and get the whole answer back.
 * That is right for /analyze and /chat, where you need the complete text to parse or return.
 */

@RestController
@RequestMapping("/api")
public class TicketController
{
    private final TicketService ticket;

    TicketController(TicketService ticket)
    {
        this.ticket = ticket;
    }

    @PostMapping("/tickets/analyze")
    TicketAnalysis supportTicket(@RequestBody @Valid AnalyzeRequest req)
    {
        return ticket.analyze(req.ticket());
    }

    record AnalyzeRequest(
            @NotBlank(message = "ticket must not be empty")
            @Size(max = 2000, message = "ticket must be at most 2000 characters")
            String ticket
    ){}
}
