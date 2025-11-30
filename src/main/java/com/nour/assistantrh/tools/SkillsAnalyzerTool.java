package com.nour.assistantrh.tools;

import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Slf4j
public class SkillsAnalyzerTool {

    private static final List<String> TECH_SKILLS = Arrays.asList(
            "java", "python", "javascript", "spring", "angular", "react",
            "docker", "kubernetes", "aws", "azure", "git", "sql", "mongodb",
            "microservices", "rest", "api", "machine learning", "ia", "ai"
    );

    private static final List<String> SOFT_SKILLS = Arrays.asList(
            "communication", "leadership", "travail équipe", "autonome",
            "gestion projet", "organisation", "créatif", "analytique"
    );

    @Tool("Analyse et extrait les compétences d'un texte")
    public String extractSkills(String text) {
        log.info("Analyse des compétences dans le texte");

        String lowerText = text.toLowerCase();

        Set<String> foundTechSkills = TECH_SKILLS.stream()
                .filter(lowerText::contains)
                .collect(Collectors.toSet());

        Set<String> foundSoftSkills = SOFT_SKILLS.stream()
                .filter(lowerText::contains)
                .collect(Collectors.toSet());

        StringBuilder result = new StringBuilder();
        result.append("Compétences techniques trouvées: ");
        result.append(foundTechSkills.isEmpty() ? "Aucune" :
                String.join(", ", foundTechSkills));
        result.append("\n\nCompétences comportementales: ");
        result.append(foundSoftSkills.isEmpty() ? "Aucune" :
                String.join(", ", foundSoftSkills));

        return result.toString();
    }

    @Tool("Compare deux ensembles de compétences")
    public String compareSkills(String skills1, String skills2) {
        log.info("Comparaison de compétences");

        Set<String> set1 = Arrays.stream(skills1.toLowerCase().split("[,;\\n]"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());

        Set<String> set2 = Arrays.stream(skills2.toLowerCase().split("[,;\\n]"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());

        Set<String> common = set1.stream()
                .filter(set2::contains)
                .collect(Collectors.toSet());

        Set<String> onlyIn1 = set1.stream()
                .filter(s -> !set2.contains(s))
                .collect(Collectors.toSet());

        Set<String> onlyIn2 = set2.stream()
                .filter(s -> !set1.contains(s))
                .collect(Collectors.toSet());

        double matchPercentage = set1.isEmpty() ? 0 :
                (common.size() * 100.0) / set1.size();

        return String.format(
                "Compétences communes: %s\n" +
                        "Compétences uniquement dans le 1er ensemble: %s\n" +
                        "Compétences manquantes (dans le 2ème): %s\n" +
                        "Pourcentage de correspondance: %.1f%%",
                common.isEmpty() ? "Aucune" : String.join(", ", common),
                onlyIn1.isEmpty() ? "Aucune" : String.join(", ", onlyIn1),
                onlyIn2.isEmpty() ? "Aucune" : String.join(", ", onlyIn2),
                matchPercentage
        );
    }
}
