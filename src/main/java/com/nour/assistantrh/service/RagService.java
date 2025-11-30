package com.nour.assistantrh.service;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentParser;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RagService {

    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;
    private final DocumentSplitter splitter;
    private final String documentsPath;

    public RagService(
            EmbeddingModel embeddingModel,
            @Value("${rag.documents-path}") String documentsPath,
            @Value("${rag.chunk-size}") int chunkSize,
            @Value("${rag.chunk-overlap}") int chunkOverlap) {

        this.embeddingModel = embeddingModel;
        this.embeddingStore = new InMemoryEmbeddingStore<>();
        this.documentsPath = documentsPath;
        this.splitter = DocumentSplitters.recursive(chunkSize, chunkOverlap);

        // Créer le dossier si nécessaire
        File dir = new File(documentsPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        log.info("RAG Service initialisé - Documents: {}", documentsPath);
    }
    public void ingestDocument(String filePath) {
        try {
            log.info("Ingestion document: {}", filePath);

            Path path = Paths.get(filePath);
            DocumentParser parser = filePath.endsWith(".pdf")
                    ? new ApachePdfBoxDocumentParser()
                    : new TextDocumentParser();

            Document document;
            try (var inputStream = java.nio.file.Files.newInputStream(path)) {
                document = parser.parse(inputStream);
            }

            // Découper en segments
            List<TextSegment> segments = splitter.split(document);

            // Générer embeddings et stocker
            for (TextSegment segment : segments) {
                Embedding embedding = embeddingModel.embed(segment).content();
                embeddingStore.add(embedding, segment);
            }

            log.info("{} segments indexés", segments.size());

        } catch (Exception e) {
            log.error("Erreur ingestion document", e);
            throw new RuntimeException("Erreur ingestion: " + e.getMessage());
        }
    }


    public List<String> search(String query, int maxResults) {
        log.info("Recherche RAG: {}", query);

        Embedding queryEmbedding = embeddingModel.embed(query).content();

        List<EmbeddingMatch<TextSegment>> matches =
                embeddingStore.findRelevant(queryEmbedding, maxResults);

        return matches.stream()
                .map(match -> match.embedded().text())
                .collect(Collectors.toList());
    }

    public String searchAndAnswer(String question) {
        List<String> relevantDocs = search(question, 3);

        if (relevantDocs.isEmpty()) {
            return "Aucun document pertinent trouvé dans la base de connaissances.";
        }

        return "Documents pertinents trouvés:\n\n" +
                String.join("\n---\n", relevantDocs);
    }
}