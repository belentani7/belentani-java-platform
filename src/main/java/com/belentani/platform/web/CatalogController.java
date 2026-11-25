package com.belentani.platform.web;
import java.util.List;
import java.util.Locale;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1")
public class CatalogController {
 public record Product(String id,String name,String description,String url) {}
 private static final List<Product> PRODUCTS = List.of(new Product("open-school","Open School","Open technology curriculum","https://open-school-sage.vercel.app/cursos.html"),new Product("secure-t","Secure T","Cybersecurity and applied AI","https://belentani7.github.io/secure-t/"));
 @GetMapping("/catalog") public List<Product> catalog(@RequestParam(defaultValue="") String q){
  String term=q.strip().toLowerCase(Locale.ROOT);
  return PRODUCTS.stream().filter(p -> (p.id()+" "+p.name()+" "+p.description()).toLowerCase(Locale.ROOT).contains(term)).toList();
 }
}
