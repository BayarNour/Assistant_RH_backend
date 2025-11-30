package com.nour.assistantrh.service;

import com.nour.assistantrh.model.Candidat;
import com.nour.assistantrh.repository.CandidatRepository;
import dev.langchain4j.model.chat.ChatLanguageModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class CvService {

    private final CandidatRepository candidatRepository;
    private final ChatLanguageModel chatModel;
    private static final String UPLOAD_DIR = System.getProperty("user.home") +
            "/assistant-rh/cvs";

    public Candidat processCvPdf(MultipartFile file) throws IOException {
        log.info("Traitement CV: {}", file.getOriginalFilename());

        // Créer le dossier si nécessaire
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Sauvegarder le fichier
        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);
        file.transferTo(filePath.toFile());

        // Extraire le texte
        String cvText = extractTextFromPdf(filePath.toFile());

        // Analyser avec l'IA
        Candidat candidat = analyzeCvWithAi(cvText);
        candidat.setCheminFichierCV(filePath.toString());

        return candidatRepository.save(candidat);
    }

    private String extractTextFromPdf(File file) throws IOException {
        try (PDDocument document = PDDocument.load(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    private Candidat analyzeCvWithAi(String cvText) {
        String prompt = String.format(
                "Analyse ce CV et extrais UNIQUEMENT les informations suivantes au format JSON:\n" +
                        "{\n" +
                        "  \"nom\": \"le nom de famille\",\n" +
                        "  \"prenom\": \"le prénom\",\n" +
                        "  \"email\": \"l'adresse email\",\n" +
                        "  \"telephone\": \"le numéro de téléphone\",\n" +
                        "  \"competences\": \"liste des compétences séparées par des virgules\",\n" +
                        "  \"experience\": \"résumé de l'expérience en 2-3 phrases\",\n" +
                        "  \"formation\": \"le diplôme principal ou formation actuelle\",\n" +
                        "  \"posteRecherche\": \"le type de poste recherché\"\n" +
                        "}\n\n" +
                        "IMPORTANT: Réponds UNIQUEMENT avec le JSON, sans texte avant ou après.\n\n" +
                        "CV:\n%s", cvText);

        String aiResponse = chatModel.generate(prompt);
        log.info("Réponse IA brute: {}", aiResponse);

        // Nettoyer la réponse (enlever les markdown, etc.)
        String cleanJson = cleanJsonResponse(aiResponse);
        log.info("JSON nettoyé: {}", cleanJson);

        // Parser manuellement le JSON (simple parsing)
        return parseJsonToCandidat(cleanJson, cvText);
    }

    private String cleanJsonResponse(String response) {
        // Enlever les balises markdown
        response = response.replaceAll("```json", "").replaceAll("```", "").trim();

        // Si la réponse commence par {, c'est bon
        int startIndex = response.indexOf('{');
        int endIndex = response.lastIndexOf('}');

        if (startIndex != -1 && endIndex != -1) {
            return response.substring(startIndex, endIndex + 1);
        }

        return response;
    }

    private Candidat parseJsonToCandidat(String json, String cvText) {
        Candidat candidat = new Candidat();

        try {
            // Parser simple avec regex (peut être amélioré avec Jackson)
            candidat.setNom(extractJsonValue(json, "nom"));
            candidat.setPrenom(extractJsonValue(json, "prenom"));
            candidat.setEmail(extractJsonValue(json, "email"));
            candidat.setTelephone(extractJsonValue(json, "telephone"));
            candidat.setCompetences(extractJsonValue(json, "competences"));
            candidat.setExperience(extractJsonValue(json, "experience"));
            candidat.setFormation(extractJsonValue(json, "formation"));
            candidat.setPosteRecherche(extractJsonValue(json, "posteRecherche"));

            // Extraire l'email avec regex si pas trouvé
            if (candidat.getEmail() == null || candidat.getEmail().isEmpty()) {
                candidat.setEmail(extractEmailFromText(cvText));
            }

            // Extraire le téléphone avec regex si pas trouvé
            if (candidat.getTelephone() == null || candidat.getTelephone().isEmpty()) {
                candidat.setTelephone(extractPhoneFromText(cvText));
            }

            // Générer un résumé
            candidat.setResume(generateResume(candidat));

        } catch (Exception e) {
            log.error("Erreur parsing JSON", e);
            // Fallback: utiliser le texte brut
            candidat.setResume(json);
            candidat.setEmail(extractEmailFromText(cvText));
            candidat.setTelephone(extractPhoneFromText(cvText));
        }

        return candidat;
    }

    private String extractJsonValue(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]+)\"");
        Matcher matcher = pattern.matcher(json);

        if (matcher.find()) {
            return matcher.group(1);
        }

        return "";
    }

    private String extractEmailFromText(String text) {
        Pattern pattern = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
        Matcher matcher = pattern.matcher(text);

        if (matcher.find()) {
            return matcher.group();
        }

        return "";
    }

    private String extractPhoneFromText(String text) {
        // Pattern pour téléphone tunisien ou international
        Pattern pattern = Pattern.compile("(\\+?\\d{1,4}[\\s.-]?)?\\(?(\\d{2,3})\\)?[\\s.-]?(\\d{3})[\\s.-]?(\\d{3,4})");
        Matcher matcher = pattern.matcher(text);

        if (matcher.find()) {
            return matcher.group().replaceAll("\\s+", " ").trim();
        }

        return "";
    }

    private String generateResume(Candidat candidat) {
        return String.format(
                "%s %s - %s avec expertise en %s. %s",
                candidat.getPrenom() != null ? candidat.getPrenom() : "",
                candidat.getNom() != null ? candidat.getNom() : "",
                candidat.getFormation() != null ? candidat.getFormation() : "Diplômé(e)",
                candidat.getCompetences() != null && !candidat.getCompetences().isEmpty()
                        ? candidat.getCompetences().split(",")[0] : "développement",
                candidat.getExperience() != null ? candidat.getExperience() : ""
        ).trim();
    }
}