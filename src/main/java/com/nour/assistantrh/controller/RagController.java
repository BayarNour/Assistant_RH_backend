package com.nour.assistantrh.controller;

import com.nour.assistantrh.service.RagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/rag")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class RagController {

    private final RagService ragService;

    @PostMapping("/ingest")
    public ResponseEntity<String> ingestDocument(
            @RequestParam("file") MultipartFile file) {

        log.info("Ingestion document: {}", file.getOriginalFilename());

        try {
            // Sauvegarder temporairement
            String tempPath = System.getProperty("java.io.tmpdir") +
                    "/" + file.getOriginalFilename();
            file.transferTo(new java.io.File(tempPath));

            ragService.ingestDocument(tempPath);

            return ResponseEntity.ok("Document indexé avec succès");

        } catch (Exception e) {
            log.error("Erreur ingestion", e);
            return ResponseEntity.internalServerError()
                    .body("Erreur: " + e.getMessage());
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<String>> search(
            @RequestParam String query,
            @RequestParam(defaultValue = "3") int maxResults) {

        try {
            List<String> results = ragService.search(query, maxResults);
            return ResponseEntity.ok(results);

        } catch (Exception e) {
            log.error("Erreur recherche", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/ask")
    public ResponseEntity<String> ask(@RequestParam String question) {
        try {
            String answer = ragService.searchAndAnswer(question);
            return ResponseEntity.ok(answer);

        } catch (Exception e) {
            log.error("Erreur question", e);
            return ResponseEntity.internalServerError()
                    .body("Erreur: " + e.getMessage());
        }
    }
}

