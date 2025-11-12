package com.dsi.aiagent.tools;

import com.dsi.aiagent.service.RagService;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class RagTool {

    @Autowired
    private RagService ragService;

    @Tool("Recherche des informations pertinentes dans tous les documents de l'entreprise. " +
            "Utilise cette fonction quand l'utilisateur pose une question sur les politiques, " +
            "procédures, horaires, ou toute information relative à l'entreprise.")
    public String searchInKnowledgeBase(String question) {
        System.out.println("🔍 Tool RAG appelé pour: " + question);
        return ragService.searchInDocuments(question, 3);
    }
}