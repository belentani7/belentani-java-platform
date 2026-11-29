package com.belentani.platform.web;

import java.util.List;
import java.util.Locale;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class CatalogController {
    public record Product(String id, String name, String description, String url) {}

    private static final List<Product> PRODUCTS = List.of(
        new Product("open-school", "Open School", "Open technology curriculum",
            "https://open-school-sage.vercel.app/cursos.html"),
        new Product("secure-t", "Secure T", "Cybersecurity and applied AI",
            "https://belentani7.github.io/secure-t/")
    );

    @GetMapping("/catalog")
    public List<Product> catalog(@RequestParam(name = "q", defaultValue = "") String q) {
        String term = q == null ? "" : q.strip().toLowerCase(Locale.ROOT);
        if (term.isEmpty()) {
            return PRODUCTS;
        }
        return PRODUCTS.stream()
            .filter(product -> (product.id() + " " + product.name() + " " + product.description())
                .toLowerCase(Locale.ROOT).contains(term))
            .toList();
    }
}
