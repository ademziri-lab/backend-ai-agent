package com.dsi.aiagent.service;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RagService {

    @Autowired
    private EmbeddingStore<TextSegment> embeddingStore;

    @Autowired
    private EmbeddingModel embeddingModel;

    public String searchInDocuments(String query, int maxResults) {
        // Créer l'embedding de la question
        Embedding queryEmbedding = embeddingModel.embed(query).content();

        // Chercher les segments les plus pertinents
        List<EmbeddingMatch<TextSegment>> matches = embeddingStore.findRelevant(
                queryEmbedding,
                maxResults,
                0.5  // score minimum de pertinence
        );

        if (matches.isEmpty()) {
            return "Aucune information trouvée dans les documents.";
        }

        // Construire le contexte à partir des résultats
        StringBuilder context = new StringBuilder("Informations trouvées dans les documents:\n\n");

        for (int i = 0; i < matches.size(); i++) {
            EmbeddingMatch<TextSegment> match = matches.get(i);
            context.append("📌 Extrait ").append(i + 1)
                    .append(" (pertinence: ").append(String.format("%.2f", match.score())).append("):\n")
                    .append(match.embedded().text()).append("\n\n");
        }

        return context.toString();
    }
}