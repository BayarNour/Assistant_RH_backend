package com.nour.assistantrh.controller;

import com.nour.assistantrh.model.Candidat;
import com.nour.assistantrh.service.CandidatService;
import com.nour.assistantrh.service.CvService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/candidats")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class CandidatController {

    private final CandidatService candidatService;
    private final CvService cvService;

    @GetMapping
    public ResponseEntity<List<Candidat>> getAllCandidats() {
        return ResponseEntity.ok(candidatService.getAllCandidats());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Candidat> getCandidatById(@PathVariable Long id) {
        return candidatService.getCandidatById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Candidat> createCandidat(@RequestBody Candidat candidat) {
        Candidat created = candidatService.createCandidat(candidat);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Candidat> updateCandidat(
            @PathVariable Long id,
            @RequestBody Candidat candidat) {
        try {
            Candidat updated = candidatService.updateCandidat(id, candidat);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCandidat(@PathVariable Long id) {
        candidatService.deleteCandidat(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/upload-cv")
    public ResponseEntity<Candidat> uploadCv(@RequestParam("file") MultipartFile file) {
        log.info("Upload CV: {}", file.getOriginalFilename());

        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            if (!file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
                return ResponseEntity.badRequest().build();
            }

            Candidat candidat = cvService.processCvPdf(file);
            return ResponseEntity.ok(candidat);

        } catch (Exception e) {
            log.error("Erreur upload CV", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/search/competence")
    public ResponseEntity<List<Candidat>> searchByCompetence(
            @RequestParam String competence) {
        return ResponseEntity.ok(
                candidatService.searchByCompetence(competence));
    }

    @GetMapping("/search/poste")
    public ResponseEntity<List<Candidat>> searchByPoste(@RequestParam String poste) {
        return ResponseEntity.ok(candidatService.searchByPoste(poste));
    }
}