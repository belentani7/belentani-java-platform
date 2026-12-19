package com.belentani.platform.web;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.Pattern;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Profile("local & !prod")
public class EducationController {
    public record Entry(String type, String group, String title, String detail) {}
    public record Page(int total, int offset, List<Entry> items) {}
    private record Indexed(Entry item, String text) {}
    private static final Pattern TOPIC = Pattern.compile("portals/([a-z0-9-]+)/index[.]html#([a-z0-9-]+)");
    private final List<Indexed> index;

    public EducationController(@Value("${BELENTANI_EDU_DIR:}") String directory,
                               @Value("${server.address:}") String address) throws IOException {
        if (directory.isBlank()) {
            index = List.of();
            return;
        }
        if (!"127.0.0.1".equals(address)) {
            throw new IllegalStateException("Education archive requires a loopback-only server");
        }
        index = load(Path.of(directory).toRealPath()).stream()
            .map(e -> new Indexed(e, normalize(e.group + " " + e.title + " " + e.detail)))
            .toList();
    }

    private static Document read(Path root, String file) throws IOException {
        Path path = root.resolve(file).toRealPath();
        if (!path.startsWith(root) || !Files.isRegularFile(path) || Files.size(path) > 4_194_304) {
            throw new IOException("Invalid archive page");
        }
        return Jsoup.parse(path.toFile(), "UTF-8");
    }

    private static List<Entry> load(Path root) throws IOException {
        var entries = new ArrayList<Entry>();
        var pages = new HashMap<String, Document>();
        var seen = new HashSet<String>();
        for (var link : read(root, "index.html").select("a.topic[href]")) {
            String href = link.attr("href");
            var match = TOPIC.matcher(href);
            if (!match.matches() || !seen.add(href)) throw new IOException("Invalid or duplicate topic");
            String portal = match.group(1);
            if (!pages.containsKey(portal)) {
                if (pages.size() >= 128) throw new IOException("Too many portals");
                pages.put(portal, read(root, "portals/" + portal + "/index.html"));
            }
            var section = pages.get(portal).getElementById(match.group(2));
            if (section == null || !section.is("section")) throw new IOException("Missing topic section");
            entries.add(new Entry("topic", portal, link.text(), section.text()));
        }
        if (entries.isEmpty()) throw new IOException("No educational topics");
        int topics = entries.size();
        for (var group : read(root, "fuentes.html").select("details")) {
            String area = group.select("summary").text().split(" · ", 2)[0];
            for (var row : group.select("tbody tr[data-search]")) {
                var cells = row.select("td");
                if (cells.size() < 3) throw new IOException("Incomplete registry row");
                entries.add(new Entry("source", area, cells.get(0).text(),
                    cells.get(1).text() + " · " + cells.get(2).text()));
            }
        }
        if (entries.size() == topics) throw new IOException("No source records");
        return entries;
    }

    private static String normalize(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("\\p{M}+", "")
            .toLowerCase(Locale.ROOT).replace('-', ' ').strip();
    }

    // Respond directly so denied access to /error cannot mask 400 and 404 as 403.
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Void> status(ResponseStatusException failure) {
        return ResponseEntity.status(failure.getStatusCode()).build();
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<Void> invalidNumber() {
        return ResponseEntity.badRequest().build();
    }

    @GetMapping("/api/v1/education")
    public Page search(@RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "all") String type,
                       @RequestParam(defaultValue = "0") int offset,
                       @RequestParam(defaultValue = "20") int limit) {
        if (index.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        if (q.length() > 160 || offset < 0 || limit < 1 || limit > 100
                || !Set.of("topic", "source", "all").contains(type)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var words = normalize(q).split("\\s+");
        var results = new ArrayList<Entry>(limit);
        int total = 0;
        for (var row : index) {
            if (!type.equals("all") && !type.equals(row.item.type)) continue;
            if (!Arrays.stream(words).allMatch(row.text::contains)) continue;
            if (total++ >= offset && results.size() < limit) results.add(row.item);
        }
        return new Page(total, offset, results);
    }
}
