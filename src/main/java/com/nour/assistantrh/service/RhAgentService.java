package com.nour.assistantrh.service;

import com.nour.assistantrh.tools.CandidatSearchTool;
import com.nour.assistantrh.tools.PdfExtractorTool;
import com.nour.assistantrh.tools.SkillsAnalyzerTool;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class RhAgentService {

    private final RhAssistant assistant;

    public RhAgentService(
            ChatLanguageModel chatModel,
            CandidatSearchTool candidatSearchTool,
            PdfExtractorTool pdfExtractorTool,
            SkillsAnalyzerTool skillsAnalyzerTool) {

        this.assistant = AiServices.builder(RhAssistant.class)
                .chatLanguageModel(chatModel)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .tools(candidatSearchTool, pdfExtractorTool, skillsAnalyzerTool)
                .build();

        log.info("Agent RH initialisé avec succès");
    }

    public String chat(String userMessage) {
        log.info("Message utilisateur: {}", userMessage);
        return assistant.chat(userMessage);
    }

    // Interface de l'assistant
    public interface RhAssistant {
        String chat(String userMessage);
    }
}
