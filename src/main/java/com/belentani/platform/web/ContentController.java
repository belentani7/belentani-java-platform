package com.belentani.platform.web;

import com.belentani.platform.service.ContentIndexingService;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/content")
@CrossOrigin(origins = "*")
public class ContentController {

    private final ContentIndexingService indexingService;

    public ContentController(ContentIndexingService indexingService) {
        this.indexingService = indexingService;
    }

    @GetMapping("/stats")
    public Map<String, Long> stats() {
        return indexingService.getStats();
    }

    @GetMapping("/search")
    public List<ContentIndexingService.ContentEntry> search(@RequestParam String q) {
        return indexingService.search(q);
    }

    @GetMapping("/type/{type}")
    public List<ContentIndexingService.ContentEntry> byType(@PathVariable String type) {
        try {
            ContentIndexingService.ContentType ct = ContentIndexingService.ContentType.valueOf(type.toUpperCase());
            return indexingService.getByType(ct);
        } catch (IllegalArgumentException e) {
            return List.of();
        }
    }

    @GetMapping("/category/{category}")
    public List<ContentIndexingService.ContentEntry> byCategory(@PathVariable String category) {
        return indexingService.getByCategory(category);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> getContent(@PathVariable String id) throws IOException {
        Optional<ContentIndexingService.ContentEntry> entry = indexingService.getById(id);
        if (entry.isEmpty()) return ResponseEntity.notFound().build();
        
        Resource resource = indexingService.loadAsResource(id);
        if (resource == null) return ResponseEntity.notFound().build();
        
        ContentIndexingService.ContentEntry e = entry.get();
        MediaType mediaType = determineMediaType(e.getFileName());
        
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + e.getFileName() + "\"")
                .body(resource);
    }

    @PostMapping("/reindex")
    public Map<String, Object> reindex() {
        indexingService.indexAll();
        return Map.of("status", "ok", "total", indexingService.getTotalCount());
    }

    private MediaType determineMediaType(String fileName) {
        String ext = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
        return switch (ext) {
            case "html", "htm" -> MediaType.TEXT_HTML;
            case "wav" -> MediaType.valueOf("audio/wav");
            case "mp3" -> MediaType.valueOf("audio/mpeg");
            case "ogg" -> MediaType.valueOf("audio/ogg");
            case "js", "mjs" -> MediaType.valueOf("application/javascript");
            case "json" -> MediaType.APPLICATION_JSON;
            case "css" -> MediaType.valueOf("text/css");
            case "png" -> MediaType.IMAGE_PNG;
            case "jpg", "jpeg" -> MediaType.IMAGE_JPEG;
            case "webp" -> MediaType.valueOf("image/webp");
            case "svg" -> MediaType.valueOf("image/svg+xml");
            default -> MediaType.APPLICATION_OCTET_STREAM;
        };
    }
}