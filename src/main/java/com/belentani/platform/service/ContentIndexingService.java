package com.belentani.platform.service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class ContentIndexingService {
    private static final Logger log = LoggerFactory.getLogger(ContentIndexingService.class);
    private static final Set<String> HTML_EXTENSIONS = Set.of(".html", ".htm");
    private static final Set<String> AUDIO_EXTENSIONS = Set.of(".wav", ".mp3", ".ogg", ".flac", ".m4a");
    private static final Set<String> WEBGL_EXTENSIONS = Set.of(".js", ".mjs", ".ts", ".glsl", ".vert", ".frag", ".json", ".gltf", ".bin", ".png", ".jpg", ".jpeg", ".webp", ".svg");

    @Value("${belentani.content.paths:}")
    private List<String> contentPaths;

    @Value("${belentani.content.auto-index:true}")
    private boolean autoIndex;

    private final Map<String, ContentEntry> contentIndex = new ConcurrentHashMap<>();
    private final Map<String, List<ContentEntry>> byCategory = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        if (autoIndex && contentPaths != null && !contentPaths.isEmpty()) {
            indexAll();
        }
    }

    public void indexAll() {
        log.info("Starting content indexing from {} paths", contentPaths.size());
        contentIndex.clear();
        byCategory.clear();
        for (String basePath : contentPaths) {
            if (basePath == null || basePath.isBlank()) continue;
            try {
                indexDirectory(Paths.get(basePath), "root");
            } catch (IOException e) {
                log.warn("Failed to index path: {}", basePath, e);
            }
        }
        log.info("Content indexing complete. Total entries: {}", contentIndex.size());
    }

    private void indexDirectory(Path dir, String category) throws IOException {
        if (!Files.exists(dir) || !Files.isDirectory(dir)) return;
        try (var stream = Files.walk(dir)) {
            stream.filter(Files::isRegularFile)
                  .forEach(file -> {
                      String ext = getExtension(file);
                      if (HTML_EXTENSIONS.contains(ext) || AUDIO_EXTENSIONS.contains(ext) || WEBGL_EXTENSIONS.contains(ext)) {
                          ContentEntry entry = createEntry(file, category);
                          if (entry != null) {
                              contentIndex.put(entry.getId(), entry);
                              byCategory.computeIfAbsent(category, k -> new ArrayList<>()).add(entry);
                          }
                      }
                  });
        }
    }

    private ContentEntry createEntry(Path file, String category) {
        try {
            String relativePath = file.toString();
            String fileName = file.getFileName().toString();
            String ext = getExtension(file);
            long size = Files.size(file);
            ContentType type = determineType(ext);
            String id = generateId(category, fileName);
            Map<String, String> metadata = new HashMap<>();
            if (type == ContentType.HTML) {
                metadata = extractHtmlMetadata(file);
            }
            return new ContentEntry(id, fileName, relativePath, type, category, size, metadata, Files.getLastModifiedTime(file).toMillis());
        } catch (IOException e) {
            log.debug("Failed to create entry for: {}", file, e);
            return null;
        }
    }
    private Map<String, String> extractHtmlMetadata(Path file) {
        Map<String, String> meta = new HashMap<>();
        try {
            String content = Files.readString(file);
            int titleStart = content.indexOf("<title>");
            if (titleStart >= 0) {
                int titleEnd = content.indexOf("</title>", titleStart);
                if (titleEnd > titleStart) {
                    meta.put("title", content.substring(titleStart + 7, titleEnd).trim());
                }
            }
        } catch (IOException e) {
            log.debug("Failed to read HTML metadata: {}", file, e);
        }
        return meta;
    }

    private String getExtension(Path file) {
        String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot);
    }

    private ContentType determineType(String extension) {
        if (HTML_EXTENSIONS.contains(extension)) return ContentType.HTML;
        if (AUDIO_EXTENSIONS.contains(extension)) return ContentType.AUDIO;
        return ContentType.WEBGL;
    }

    private String generateId(String category, String fileName) {
        return UUID.nameUUIDFromBytes((category + "/" + fileName).getBytes(StandardCharsets.UTF_8)).toString();
    }

    public Optional<ContentEntry> getById(String id) {
        return Optional.ofNullable(contentIndex.get(id));
    }

    public org.springframework.core.io.Resource loadAsResource(String id) throws IOException {
        ContentEntry entry = contentIndex.get(id);
        if (entry == null) return null;
        UrlResource resource = new UrlResource(Paths.get(entry.path).toUri());
        return resource.isReadable() ? resource : null;
    }

    public List<ContentEntry> search(String query) {
        if (query == null || query.isBlank()) return List.copyOf(contentIndex.values());
        String term = query.toLowerCase(Locale.ROOT);
        return contentIndex.values().stream()
                .filter(entry -> entry.fileName.toLowerCase(Locale.ROOT).contains(term))
                .toList();
    }

    public List<ContentEntry> getByType(ContentType type) {
        return contentIndex.values().stream().filter(entry -> entry.type == type).toList();
    }

    public List<ContentEntry> getByCategory(String category) {
        return List.copyOf(byCategory.getOrDefault(category, List.of()));
    }

    public Map<String, Long> getStats() {
        return Arrays.stream(ContentType.values()).collect(Collectors.toMap(
                type -> type.name().toLowerCase(Locale.ROOT),
                type -> (long) getByType(type).size()));
    }

    public int getTotalCount() {
        return contentIndex.size();
    }

    public enum ContentType { HTML, AUDIO, WEBGL }

    public record ContentEntry(String id, String fileName, String path, ContentType type,
                               String category, long size, Map<String, String> metadata, long modifiedAt) {
        public String getId() { return id; }
        public String getFileName() { return fileName; }
    }
}
