package com.nour.assistantrh.tools;

import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;
import java.io.File;

@Component
@Slf4j
public class PdfExtractorTool {

    @Tool("Extrait le texte d'un fichier PDF")
    public String extractTextFromPdf(String filePath) {
        log.info("Extraction texte du PDF: {}", filePath);

        try {
            File file = new File(filePath);
            if (!file.exists()) {
                return "Fichier PDF non trouvé: " + filePath;
            }

            try (PDDocument document = PDDocument.load(file)) {
                PDFTextStripper stripper = new PDFTextStripper();
                String text = stripper.getText(document);

                log.info("Texte extrait avec succès ({} caractères)", text.length());
                return text;
            }

        } catch (Exception e) {
            log.error("Erreur extraction PDF", e);
            return "Erreur lors de l'extraction: " + e.getMessage();
        }
    }
}