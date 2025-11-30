package com.nour.assistantrh.service;

import com.nour.assistantrh.model.Candidat;
import com.nour.assistantrh.model.Evaluation;
import com.nour.assistantrh.model.Poste;
import com.nour.assistantrh.repository.CandidatRepository;
import com.nour.assistantrh.repository.EvaluationRepository;
import com.nour.assistantrh.repository.PosteRepository;
import dev.langchain4j.model.chat.ChatLanguageModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class EvaluationService {

    private final EvaluationRepository evaluationRepository;
    private final CandidatRepository candidatRepository;
    private final PosteRepository posteRepository;
    private final ChatLanguageModel chatModel;

    public Evaluation evaluerCandidatPourPoste(Long candidatId, Long posteId) {
        log.info("Evaluation candidat {} pour poste {}", candidatId, posteId);

        Optional<Candidat> candidatOpt = candidatRepository.findById(candidatId);
        Optional<Poste> posteOpt = posteRepository.findById(posteId);

        if (candidatOpt.isEmpty() || posteOpt.isEmpty()) {
            throw new RuntimeException("Candidat ou Poste non trouvé");
        }

        Candidat candidat = candidatOpt.get();
        Poste poste = posteOpt.get();

        // Analyse avec IA
        String prompt = String.format(
                "Tu es un expert RH. Évalue la correspondance entre ce candidat et ce poste.\n\n" +
                        "CANDIDAT:\n" +
                        "Nom: %s %s\n" +
                        "Compétences: %s\n" +
                        "Expérience: %s\n" +
                        "Formation: %s\n\n" +
                        "POSTE:\n" +
                        "Titre: %s\n" +
                        "Description: %s\n" +
                        "Compétences requises: %s\n" +
                        "Expérience requise: %s\n\n" +
                        "Fournis:\n" +
                        "1. Un score de correspondance sur 100\n" +
                        "2. Une analyse détaillée\n" +
                        "3. Les points forts du candidat\n" +
                        "4. Les points faibles ou lacunes",
                candidat.getNom(), candidat.getPrenom(),
                candidat.getCompetences(), candidat.getExperience(),
                candidat.getFormation(), poste.getTitre(),
                poste.getDescription(), poste.getCompetencesRequises(),
                poste.getExperienceRequise()
        );

        String aiAnalysis = chatModel.generate(prompt);

        // Parser le score (simplification)
        double score = extractScore(aiAnalysis);

        Evaluation evaluation = Evaluation.builder()
                .candidat(candidat)
                .poste(poste)
                .scoreCorrespondance(score)
                .analyse(aiAnalysis)
                .pointsForts(extractPointsForts(aiAnalysis))
                .pointsFaibles(extractPointsFaibles(aiAnalysis))
                .build();

        return evaluationRepository.save(evaluation);
    }

    // NOUVEAU: Récupérer une évaluation par ID
    public Optional<Evaluation> getEvaluationById(Long id) {
        return evaluationRepository.findById(id);
    }

    // NOUVEAU: Récupérer toutes les évaluations
    public List<Evaluation> getAllEvaluations() {
        return evaluationRepository.findAll();
    }

    public List<Evaluation> getEvaluationsByCandidat(Long candidatId) {
        return evaluationRepository.findByCandidatId(candidatId);
    }

    public List<Evaluation> getEvaluationsByPoste(Long posteId) {
        return evaluationRepository.findByPosteId(posteId);
    }

    private double extractScore(String text) {
        // Recherche de patterns comme "85/100", "Score: 85", etc.
        String[] patterns = {"(\\d+)/100", "score[:\\s]+(\\d+)", "(\\d+)\\s*%"};

        for (String pattern : patterns) {
            java.util.regex.Pattern p = java.util.regex.Pattern.compile(
                    pattern, java.util.regex.Pattern.CASE_INSENSITIVE);
            java.util.regex.Matcher m = p.matcher(text);
            if (m.find()) {
                try {
                    return Double.parseDouble(m.group(1));
                } catch (Exception e) {
                    log.warn("Erreur parsing score", e);
                }
            }
        }

        return 0.0;
    }

    private String extractPointsForts(String text) {
        return extractBetween(text, "points forts", "points faibles");
    }

    private String extractPointsFaibles(String text) {
        return extractAfter(text, "points faibles");
    }

    private String extractBetween(String text, String start, String end) {
        text = text.toLowerCase();
        int startIdx = text.indexOf(start);
        if (startIdx == -1) return "";

        int endIdx = text.indexOf(end, startIdx);
        if (endIdx == -1) endIdx = text.length();

        return text.substring(startIdx, endIdx).trim();
    }

    private String extractAfter(String text, String marker) {
        text = text.toLowerCase();
        int idx = text.indexOf(marker);
        if (idx == -1) return "";

        return text.substring(idx).trim();
    }
}