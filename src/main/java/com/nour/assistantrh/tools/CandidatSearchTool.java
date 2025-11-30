package com.nour.assistantrh.tools;

import com.nour.assistantrh.model.Candidat;
import com.nour.assistantrh.repository.CandidatRepository;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class CandidatSearchTool {

    private final CandidatRepository candidatRepository;

    @Tool("Recherche des candidats par compétence")
    public String searchCandidatsBySkill(String competence) {
        log.info("Recherche candidats avec compétence: {}", competence);

        List<Candidat> candidats = candidatRepository
                .findByCompetencesContainingIgnoreCase(competence);

        if (candidats.isEmpty()) {
            return "Aucun candidat trouvé avec la compétence: " + competence;
        }

        return candidats.stream()
                .map(c -> String.format("%s %s - Compétences: %s",
                        c.getNom(), c.getPrenom(), c.getCompetences()))
                .collect(Collectors.joining("\n"));
    }

    @Tool("Liste tous les candidats disponibles")
    public String listAllCandidats() {
        log.info("Récupération de tous les candidats");

        List<Candidat> candidats = candidatRepository.findAll();

        if (candidats.isEmpty()) {
            return "Aucun candidat dans la base de données";
        }

        return candidats.stream()
                .map(c -> String.format("ID: %d - %s %s (%s) - Poste recherché: %s",
                        c.getId(), c.getNom(), c.getPrenom(),
                        c.getEmail(), c.getPosteRecherche()))
                .collect(Collectors.joining("\n"));
    }

    @Tool("Obtenir les détails complets d'un candidat")
    public String getCandidatDetails(Long candidatId) {
        log.info("Récupération détails candidat ID: {}", candidatId);

        return candidatRepository.findById(candidatId)
                .map(c -> String.format(
                        "Nom: %s %s\nEmail: %s\nTéléphone: %s\n" +
                                "Compétences: %s\nExpérience: %s\n" +
                                "Formation: %s\nPoste recherché: %s\nRésumé: %s",
                        c.getNom(), c.getPrenom(), c.getEmail(), c.getTelephone(),
                        c.getCompetences(), c.getExperience(),
                        c.getFormation(), c.getPosteRecherche(), c.getResume()))
                .orElse("Candidat non trouvé");
    }
}
