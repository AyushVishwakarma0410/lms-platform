package com.lms.lms_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms.lms_backend.repository.MaterialRepository;
import com.lms.lms_backend.security.Access;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.http.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    private final MaterialRepository materials;
    private final Access access;
    private final ObjectMapper json;
    @Value("${gemini.api-key:}")
    private String key;
    @Value("${gemini.model:gemini-3.8-flash}")
    private String model;

    public AiController(MaterialRepository materials, Access access, ObjectMapper json) {
        this.materials = materials;
        this.access = access;
        this.json = json;
    }

    // Returns a draft only: the tutor reviews it before publishing
    @PostMapping("/quiz/{materialId}")
    public ResponseEntity<?> quiz(@PathVariable Long materialId) throws Exception {
        var m = materials.findById(materialId).orElse(null);
        if (m == null || !access.course(m.getCourseId())) return ResponseEntity.status(403).build();
        if (m.getStoredName() == null || !m.getStoredName().endsWith(".pdf")) {
            return ResponseEntity.badRequest().body("Choose a PDF material");
        }
        if (key.isBlank()) return ResponseEntity.badRequest().body("AI drafting needs a GEMINI_API_KEY");
        Path file = Path.of("uploads", m.getStoredName());
        if (Files.size(file) > 10_000_000) return ResponseEntity.badRequest().body("Use a PDF under 10 MB");

        var document = Map.of("inline_data", Map.of("mime_type", "application/pdf",
                "data", Base64.getEncoder().encodeToString(Files.readAllBytes(file))));
        var ask = Map.of("text", "Write 5 multiple choice questions that test this document. "
                + "Reply with only a JSON array of objects with keys prompt, a, b, c, d, correct (0 to 3).");
        var body = Map.of("contents", List.of(Map.of("parts", List.of(document, ask))),
                "generationConfig", Map.of("responseMimeType", "application/json"));
        var request = HttpRequest.newBuilder(URI.create(
                        "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent"))
                .timeout(Duration.ofSeconds(90))
                .header("x-goog-api-key", key)
                .header("content-type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)))
                .build();
        var reply = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        if (reply.statusCode() != 200) {
            System.out.println("AI error " + reply.statusCode() + ": " + reply.body());
            return ResponseEntity.status(502).body("The AI service returned error " + reply.statusCode() + ". Try again shortly.");
        }
        StringBuilder text = new StringBuilder();
        json.readTree(reply.body()).path("candidates").path(0).path("content").path("parts")
                .forEach(part -> text.append(part.path("text").asText()));
        int start = text.indexOf("["), end = text.lastIndexOf("]");
        if (start < 0 || end < start) return ResponseEntity.status(502).body("The AI reply was not a quiz. Try again.");
        return ResponseEntity.ok(json.readTree(text.substring(start, end + 1)));
    }
}
