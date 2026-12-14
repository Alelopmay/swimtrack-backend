package com.alejandroLopez.Controller;

import com.alejandroLopez.DTO.LenexData;
import com.alejandroLopez.service.LenexImportService;
import com.alejandroLopez.service.LenexParserService;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/lenex")
@CrossOrigin(origins = "*") // Pon la URL del front si quieres más seguridad
public class LenexController {

    private final LenexImportService lenexImportService;
    private final LenexParserService lenexParserService;

    public LenexController(
            LenexImportService lenexImportService,
            LenexParserService lenexParserService
    ) {
        this.lenexImportService = lenexImportService;
        this.lenexParserService = lenexParserService;
    }

    // ------------------------------------------------------------
    // PREVIEW
    // ------------------------------------------------------------
    @PostMapping("/preview")
    public ResponseEntity<?> previewLenex(@RequestParam("file") MultipartFile file) {
        try {
            String xmlContent = lenexImportService.extractXmlFromLenex(file);
            LenexData parsed = lenexParserService.parse(xmlContent);
            return ResponseEntity.ok(parsed);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    "Error al procesar archivo LENEX: " + e.getMessage()
            );
        }
    }

    // ------------------------------------------------------------
    // UPLOAD
    // ------------------------------------------------------------
    @PostMapping("/upload")
    public ResponseEntity<?> uploadLenex(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "mode") String mode,
            @RequestParam(value = "clubs", required = false) String clubsJson
    ) {

        try {
            List<String> clubs = new ArrayList<>();

            // 🟦 Parsear lista JSON de clubs seleccionados
            if (clubsJson != null && !clubsJson.isBlank()) {
                try {
                    clubs = new ObjectMapper().readValue(
                            clubsJson,
                            new TypeReference<List<String>>() {}
                    );
                } catch (Exception ex) {
                    return ResponseEntity
                            .badRequest()
                            .body("Error al interpretar lista de clubes.");
                }
            }

            // 🟩 Enviar todo al servicio
            lenexImportService.importLenex(file, mode, clubs);

            return ResponseEntity.ok("LENEX importado correctamente");

        } catch (Exception e) {
            return ResponseEntity
                    .status(400)
                    .body("Error al importar: " + e.getMessage());
        }
    }
}
