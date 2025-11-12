package com.dsi.aiagent.tools;

import dev.langchain4j.agent.tool.Tool;
import org.apache.commons.io.FileUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class FileReaderTool {

    private static final String DATA_PATH = "src/main/resources/data/";

    @Tool("Lit le contenu d'un fichier texte. Paramètre: nom du fichier (ex: test.txt)")
    public String readTextFile(String fileName) {
        try {
            File file = new File(DATA_PATH + fileName);
            if (!file.exists()) {
                return "Erreur: Le fichier " + fileName + " n'existe pas.";
            }
            System.out.println("Tool appelé: Lecture du fichier " + fileName);
            return FileUtils.readFileToString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "Erreur lors de la lecture du fichier: " + e.getMessage();
        }
    }

    @Tool("Lit le contenu d'un fichier PDF. Paramètre: nom du fichier (ex: rapport.pdf)")
    public String readPdfFile(String fileName) {
        try {
            File file = new File(DATA_PATH + fileName);
            if (!file.exists()) {
                return "Erreur: Le fichier " + fileName + " n'existe pas.";
            }
            System.out.println("Tool appelé: Lecture du PDF " + fileName);

            PDDocument document = PDDocument.load(file);
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            document.close();

            return text;
        } catch (IOException e) {
            return "Erreur lors de la lecture du PDF: " + e.getMessage();
        }
    }

    @Tool("Liste tous les fichiers disponibles dans le dossier data")
    public String listFiles() {
        System.out.println("Tool appelé: Liste des fichiers");
        File folder = new File(DATA_PATH);
        File[] files = folder.listFiles();

        if (files == null || files.length == 0) {
            return "Aucun fichier trouvé dans le dossier data.";
        }

        StringBuilder result = new StringBuilder("Fichiers disponibles:\n");
        for (File file : files) {
            if (file.isFile()) {
                result.append("- ").append(file.getName()).append("\n");
            }
        }
        return result.toString();
    }
}