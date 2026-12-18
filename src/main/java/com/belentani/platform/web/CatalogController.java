package com.belentani.platform.web;

import java.text.Normalizer;
import java.util.List;
import java.util.regex.Pattern;
import java.util.Locale;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador del Catálogo Unificado de Productos y Plataformas Belentani.
 * 
 * @author Pedro Belentani (BELENTANI)
 * @version 1.2.0
 */
@RestController
@RequestMapping("/api/v1")
public class CatalogController {

    public record Product(
        String id,
        String name,
        String category,
        String description,
        String url,
        String badge
    ) {}

    private static final List<Product> PRODUCTS = List.of(
        new Product(
            "judas-experience",
            "The Judas Experience",
            "Música & WebGL",
            "Obra digital interactiva de 5 capítulos, motor armónico 432 Hz y archivo histórico de 300 galaxias.",
            "http://localhost:3000/judas",
            "432 Hz / Three.js"
        ),
        new Product(
            "disco-gospel",
            "Álbum Gospel — Ouro de Volta",
            "Música Sacra & Urbana",
            "Colección canónica de 15 pistas maestras (24-bit/48kHz) con afinación de Verdi a 432 Hz y perfiles Google Clone Voice.",
            "http://localhost:3000/music",
            "Master 24-bit"
        ),
        new Product(
            "omega-backend",
            "OMEGA Megatron Java Gateway",
            "Sistemas & Backend",
            "Pasarela empresarial en Java 21 LTS y Spring Boot con orquestación Aion Workforce y política Zero-Email.",
            "http://localhost:8080",
            "Java 21 LTS"
        ),
        new Product(
            "secure-t",
            "Secure-T Platform",
            "Ciberseguridad & IA",
            "Plataforma de moderación de contenido sensible, escalado de incidentes y detección de desinformación.",
            "https://belentani7.github.io/secure-t/",
            "Trust & Safety"
        ),
        new Product(
            "open-school",
            "Belentani Open School",
            "Educación Tecnológica",
            "Currículo abierto de tecnología aplicada, desarrollo multi-agente e inteligencia artificial.",
            "https://open-school-sage.vercel.app/cursos.html",
            "Educación"
        ),
        new Product(
            "fazluiz3d",
            "FazLuiz 3D Ecosystem",
            "Creative Tech",
            "Experiencias interactivas 3D y visualizaciones espaciales WebGL.",
            "https://belentani.es",
            "WebGL 3D"
        )
    );

    private static final Pattern MARKS = Pattern.compile("\\p{M}+");

    private static String normalize(String value) {
        return MARKS.matcher(Normalizer.normalize(value, Normalizer.Form.NFD))
                .replaceAll("").toLowerCase(Locale.ROOT).strip();
    }

    @GetMapping("/catalog")
    public List<Product> catalog(@RequestParam(defaultValue = "") String q) {
        String term = normalize(q == null ? "" : q);
        if (term.isEmpty()) {
            return PRODUCTS;
        }
        return PRODUCTS.stream()
                .filter(p -> normalize(String.join(" ", p.id(), p.name(), p.category(),
                        p.description(), p.badge())).contains(term))
                .toList();
    }
}
