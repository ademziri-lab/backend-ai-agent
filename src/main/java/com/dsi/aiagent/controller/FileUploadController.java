package com.dsi.aiagent.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
public class FileUploadController {

    private static final String UPLOAD_DIR = "src/main/resources/data/";

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("Fichier vide");
            }

            // Vérifier l'extension
            String fileName = file.getOriginalFilename();
            String extension = fileName.substring(fileName.lastIndexOf(".")).toLowerCase();

            if (!extension.equals(".pdf") && !extension.equals(".txt") && !extension.equals(".csv")) {
                return ResponseEntity.badRequest()
                        .body("Type de fichier non supporté. Utilisez .pdf, .txt ou .csv");
            }

            // Créer le dossier si nécessaire
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // Sauvegarder le fichier
            Path filePath = Paths.get(UPLOAD_DIR + fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            System.out.println("✅ Fichier uploadé: " + fileName);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Fichier uploadé avec succès: " + fileName);
            response.put("filename", fileName);
            response.put("size", String.valueOf(file.getSize()));
            response.put("type", extension);

            return ResponseEntity.ok(response);

        } catch (IOException e) {
            System.err.println("❌ Erreur upload: " + e.getMessage());
            return ResponseEntity.internalServerError()
                    .body("Erreur lors de l'upload: " + e.getMessage());
        }
    }

    @GetMapping("/list")
    public ResponseEntity<?> listFiles() {
        File folder = new File(UPLOAD_DIR);
        File[] files = folder.listFiles();

        if (files == null || files.length == 0) {
            return ResponseEntity.ok(new String[]{});
        }

        String[] fileNames = new String[files.length];
        for (int i = 0; i < files.length; i++) {
            if (files[i].isFile()) {
                fileNames[i] = files[i].getName();
            }
        }

        return ResponseEntity.ok(fileNames);
    }

    @DeleteMapping("/delete/{filename}")
    public ResponseEntity<?> deleteFile(@PathVariable String filename) {
        try {
            Path filePath = Paths.get(UPLOAD_DIR + filename);
            Files.deleteIfExists(filePath);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Fichier supprimé: " + filename);

            return ResponseEntity.ok(response);

        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body("Erreur lors de la suppression: " + e.getMessage());
        }
    }
}