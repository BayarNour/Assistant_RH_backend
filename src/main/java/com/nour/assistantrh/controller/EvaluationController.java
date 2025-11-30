package com.nour.assistantrh.controller;

import com.nour.assistantrh.model.Evaluation;
import com.nour.assistantrh.service.EvaluationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/evaluations")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class EvaluationController {

    private final EvaluationService evaluationService;

    @PostMapping("/evaluer")
    public ResponseEntity<Evaluation> evaluerCandidat(
            @RequestParam Long candidatId,
            @RequestParam Long posteId) {

        log.info("Evaluation candidat {} pour poste {}", candidatId, posteId);

        try {
            Evaluation evaluation = evaluationService
                    .evaluerCandidatPourPoste(candidatId, posteId);
            return ResponseEntity.ok(evaluation);

        } catch (Exception e) {
            log.error("Erreur évaluation", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    // NOUVEAU: Récupérer une évaluation par ID
    @GetMapping("/{id}")
    public ResponseEntity<Evaluation> getEvaluationById(@PathVariable Long id) {
        log.info("Récupération évaluation ID: {}", id);

        try {
            return evaluationService.getEvaluationById(id)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());

        } catch (Exception e) {
            log.error("Erreur récupération évaluation", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    // NOUVEAU: Récupérer toutes les évaluations
    @GetMapping
    public ResponseEntity<List<Evaluation>> getAllEvaluations() {
        log.info("Récupération de toutes les évaluations");

        try {
            List<Evaluation> evaluations = evaluationService.getAllEvaluations();
            return ResponseEntity.ok(evaluations);

        } catch (Exception e) {
            log.error("Erreur récupération évaluations", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/candidat/{candidatId}")
    public ResponseEntity<List<Evaluation>> getEvaluationsByCandidat(
            @PathVariable Long candidatId) {
        return ResponseEntity.ok(
                evaluationService.getEvaluationsByCandidat(candidatId));
    }

    @GetMapping("/poste/{posteId}")
    public ResponseEntity<List<Evaluation>> getEvaluationsByPoste(
            @PathVariable Long posteId) {
        return ResponseEntity.ok(
                evaluationService.getEvaluationsByPoste(posteId));
    }
}