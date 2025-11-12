package com.dsi.aiagent.tools;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

import java.io.FileReader;
import java.io.IOException;
import java.util.*;

@Component
public class CsvAnalyzerTool {

    private static final String DATA_PATH = "src/main/resources/data/";

    @Tool("Lit et affiche le contenu d'un fichier CSV. Paramètre: nom du fichier (ex: ventes.csv)")
    public String readCsv(String fileName) {
        try {
            System.out.println("Tool appelé: Lecture du CSV " + fileName);

            CSVReader reader = new CSVReader(new FileReader(DATA_PATH + fileName));
            List<String[]> rows = reader.readAll();
            reader.close();

            if (rows.isEmpty()) {
                return "Le fichier CSV est vide.";
            }

            StringBuilder result = new StringBuilder();
            result.append("Contenu du fichier ").append(fileName).append(":\n\n");

            // En-têtes
            String[] headers = rows.get(0);
            result.append(String.join(" | ", headers)).append("\n");
            result.append("-".repeat(50)).append("\n");

            // Données
            for (int i = 1; i < rows.size(); i++) {
                result.append(String.join(" | ", rows.get(i))).append("\n");
            }

            return result.toString();

        } catch (IOException | CsvException e) {
            return "Erreur lors de la lecture du CSV: " + e.getMessage();
        }
    }

    @Tool("Calcule le total d'une colonne numérique dans un fichier CSV. Paramètres: nom du fichier, nom de la colonne")
    public String calculateSum(String fileName, String columnName) {
        try {
            System.out.println("Tool appelé: Calcul de la somme de la colonne " + columnName);

            CSVReader reader = new CSVReader(new FileReader(DATA_PATH + fileName));
            List<String[]> rows = reader.readAll();
            reader.close();

            if (rows.isEmpty()) {
                return "Le fichier CSV est vide.";
            }

            String[] headers = rows.get(0);
            int columnIndex = -1;

            for (int i = 0; i < headers.length; i++) {
                if (headers[i].trim().equalsIgnoreCase(columnName.trim())) {
                    columnIndex = i;
                    break;
                }
            }

            if (columnIndex == -1) {
                return "Colonne '" + columnName + "' non trouvée. Colonnes disponibles: " +
                        String.join(", ", headers);
            }

            double sum = 0;
            for (int i = 1; i < rows.size(); i++) {
                try {
                    sum += Double.parseDouble(rows.get(i)[columnIndex]);
                } catch (NumberFormatException e) {
                    // Ignorer les valeurs non numériques
                }
            }

            return "La somme de la colonne '" + columnName + "' est: " + sum;

        } catch (IOException | CsvException e) {
            return "Erreur: " + e.getMessage();
        }
    }

    @Tool("Compte le nombre de lignes dans un fichier CSV. Paramètre: nom du fichier")
    public String countRows(String fileName) {
        try {
            System.out.println("Tool appelé: Comptage des lignes du CSV");

            CSVReader reader = new CSVReader(new FileReader(DATA_PATH + fileName));
            List<String[]> rows = reader.readAll();
            reader.close();

            int dataRows = rows.size() - 1; // -1 pour exclure l'en-tête

            return "Le fichier " + fileName + " contient " + dataRows + " lignes de données " +
                    "(hors en-tête).";

        } catch (IOException | CsvException e) {
            return "Erreur: " + e.getMessage();
        }
    }
}