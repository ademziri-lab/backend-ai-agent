package com.dsi.aiagent.config;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentParser;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import static dev.langchain4j.data.document.loader.FileSystemDocumentLoader.loadDocument;

@Configuration
public class RagConfig {

    private static final String DATA_PATH = "src/main/resources/data/";

    @Bean
    public EmbeddingModel embeddingModel() {
        return new AllMiniLmL6V2EmbeddingModel();
    }

    @Bean
    public EmbeddingStore<TextSegment> embeddingStore(EmbeddingModel embeddingModel) {
        EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

        // Charger et indexer tous les documents
        try {
            System.out.println("🔄 Chargement des documents pour le RAG...");

            List<Document> documents = loadDocuments();

            // Découper les documents en segments
            DocumentSplitter splitter = DocumentSplitters.recursive(
                    300,  // taille max d'un segment
                    50    // overlap entre segments
            );

            // Créer l'ingestor
            EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                    .documentSplitter(splitter)
                    .embeddingModel(embeddingModel)
                    .embeddingStore(embeddingStore)
                    .build();

            // Ingérer tous les documents
            ingestor.ingest(documents);

            System.out.println("✅ " + documents.size() + " document(s) indexé(s) avec succès!");

        } catch (Exception e) {
            System.err.println("❌ Erreur lors du chargement des documents: " + e.getMessage());
        }

        return embeddingStore;
    }

    private List<Document> loadDocuments() throws IOException {
        List<Document> documents = new ArrayList<>();

        File dataDir = new File(DATA_PATH);
        if (!dataDir.exists() || !dataDir.isDirectory()) {
            System.out.println("⚠️ Dossier data/ introuvable");
            return documents;
        }

        File[] files = dataDir.listFiles();
        if (files == null) {
            return documents;
        }

        DocumentParser textParser = new TextDocumentParser();
        DocumentParser pdfParser = new ApachePdfBoxDocumentParser();

        for (File file : files) {
            if (file.isFile()) {
                String fileName = file.getName().toLowerCase();

                try {
                    if (fileName.endsWith(".txt")) {
                        Document doc = loadDocument(file.toPath(), textParser);
                        documents.add(doc);
                        System.out.println("📄 Chargé: " + file.getName());

                    } else if (fileName.endsWith(".pdf")) {
                        Document doc = loadDocument(file.toPath(), pdfParser);
                        documents.add(doc);
                        System.out.println("📕 Chargé: " + file.getName());
                    }
                    // On ignore les CSV car on les traite différemment avec le tool

                } catch (Exception e) {
                    System.err.println("⚠️ Erreur lors du chargement de " + file.getName() + ": " + e.getMessage());
                }
            }

        }

        return documents;

    }
    public void reloadDocuments(EmbeddingStore<TextSegment> embeddingStore, EmbeddingModel embeddingModel) {
        try {
            System.out.println("🔄 Rechargement des documents...");

            List<Document> documents = loadDocuments();

            DocumentSplitter splitter = DocumentSplitters.recursive(300, 50);

            EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                    .documentSplitter(splitter)
                    .embeddingModel(embeddingModel)
                    .embeddingStore(embeddingStore)
                    .build();

            ingestor.ingest(documents);

            System.out.println("✅ Documents rechargés!");

        } catch (Exception e) {
            System.err.println("❌ Erreur rechargement: " + e.getMessage());
        }
    }
}