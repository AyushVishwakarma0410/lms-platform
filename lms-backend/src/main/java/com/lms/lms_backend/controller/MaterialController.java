package com.lms.lms_backend.controller;

import com.lms.lms_backend.model.Material;
import com.lms.lms_backend.repository.MaterialRepository;
import com.lms.lms_backend.security.Access;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/materials")
public class MaterialController {

    private static final Path FOLDER = Path.of("uploads");
    private static final String YOUTUBE = "https://(www\\.youtube\\.com/watch\\?v=|youtu\\.be/)[\\w-]{11}([?&].*)?";

    private final MaterialRepository materials;
    private final Access access;
    @org.springframework.beans.factory.annotation.Autowired
    private com.lms.lms_backend.service.Modules modules;

    public MaterialController(MaterialRepository materials, Access access) {
        this.materials = materials;
        this.access = access;
    }

    private boolean canView(Long courseId, Authentication auth) {
        return access.course(courseId) || materials.isEnrolled(courseId, auth.getName());
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Material>> list(@PathVariable Long courseId, Authentication auth) {
        if (!canView(courseId, auth)) return ResponseEntity.status(403).build();
        int open = access.course(courseId) ? Integer.MAX_VALUE : modules.openUpTo(courseId, auth.getName());
        return ResponseEntity.ok(materials.findByCourseIdOrderById(courseId).stream()
                .filter(m -> com.lms.lms_backend.service.Modules.number(m.getModule()) <= open).toList());
    }

    @PreAuthorize("@access.course(#courseId)")
    @PostMapping("/course/{courseId}")
    public ResponseEntity<?> add(@PathVariable Long courseId,
                                 @RequestParam String title,
                                 @RequestParam String type,
                                 @RequestParam(required = false) String url,
                                 @RequestParam(required = false) Integer module,
                                 @RequestParam(required = false) MultipartFile file) throws IOException {
        if (title.isBlank() || !List.of("BOOK", "NOTES", "VIDEO").contains(type)) {
            return ResponseEntity.badRequest().body("A title and a valid type are required");
        }
        Material m = new Material();
        m.setCourseId(courseId);
        m.setTitle(title.trim());
        m.setType(type);
        m.setModule(module);

        if (file != null && !file.isEmpty()) {
            String name = String.valueOf(file.getOriginalFilename()).toLowerCase();
            boolean ok = type.equals("VIDEO") ? name.endsWith(".mp4") : name.endsWith(".pdf");
            if (!ok) return ResponseEntity.badRequest().body("Books and notes must be PDF, videos must be MP4");
            m.setStoredName(UUID.randomUUID() + name.substring(name.lastIndexOf('.')));
            Files.createDirectories(FOLDER);
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, FOLDER.resolve(m.getStoredName()));
            }
        } else if (type.equals("VIDEO") && url != null && url.trim().matches(YOUTUBE)) {
            m.setUrl(url.trim());
        } else {
            return ResponseEntity.badRequest().body("Choose a file, or paste a YouTube link for a video");
        }
        return ResponseEntity.ok(materials.save(m));
    }

    @GetMapping("/{id}/file")
    public ResponseEntity<FileSystemResource> file(@PathVariable Long id, Authentication auth) {
        Material m = materials.findById(id).orElse(null);
        if (m == null || !m.isFile()) return ResponseEntity.notFound().build();
        if (!canView(m.getCourseId(), auth) || (!access.course(m.getCourseId())
                && com.lms.lms_backend.service.Modules.number(m.getModule()) > modules.openUpTo(m.getCourseId(), auth.getName()))) return ResponseEntity.status(403).build();
        MediaType kind = m.getStoredName().endsWith(".pdf") ? MediaType.APPLICATION_PDF : MediaType.valueOf("video/mp4");
        return ResponseEntity.ok().contentType(kind).body(new FileSystemResource(FOLDER.resolve(m.getStoredName())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) throws IOException {
        Material m = materials.findById(id).orElse(null);
        if (m == null) return ResponseEntity.notFound().build();
        if (!access.course(m.getCourseId())) return ResponseEntity.status(403).build();
        if (m.isFile()) Files.deleteIfExists(FOLDER.resolve(m.getStoredName()));
        materials.delete(m);
        return ResponseEntity.noContent().build();
    }
}
