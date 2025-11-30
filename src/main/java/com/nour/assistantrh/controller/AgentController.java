package com.nour.assistantrh.controller;

import com.nour.assistantrh.dto.ChatRequest;
import com.nour.assistantrh.dto.ChatResponse;
import com.nour.assistantrh.service.RhAgentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class AgentController {

    private final RhAgentService rhAgentService;

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        log.info("Requête chat: {}", request.getMessage());

        try {
            String response = rhAgentService.chat(request.getMessage());

            return ResponseEntity.ok(ChatResponse.builder()
                    .response(response)
                    .toolUsed("agent")
                    .build());

        } catch (Exception e) {
            log.error("Erreur chat", e);
            return ResponseEntity.internalServerError()
                    .body(ChatResponse.builder()
                            .response("Erreur: " + e.getMessage())
                            .build());
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Agent RH opérationnel");
    }
}
