package com.nour.assistantrh.controller;

import com.nour.assistantrh.model.Poste;
import com.nour.assistantrh.service.PosteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/postes")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class PosteController {

    private final PosteService posteService;

    @GetMapping
    public ResponseEntity<List<Poste>> getAllPostes() {
        return ResponseEntity.ok(posteService.getAllPostes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Poste> getPosteById(@PathVariable Long id) {
        return posteService.getPosteById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Poste> createPoste(@RequestBody Poste poste) {
        Poste created = posteService.createPoste(poste);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Poste> updatePoste(
            @PathVariable Long id,
            @RequestBody Poste poste) {
        try {
            Poste updated = posteService.updatePoste(id, poste);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePoste(@PathVariable Long id) {
        posteService.deletePoste(id);
        return ResponseEntity.noContent().build();
    }
}
