package pe.techstore.controller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.techstore.repository.BrandRepository;
import pe.techstore.repository.CategoryRepository;

@RestController
public class CatalogController {
    private final CategoryRepository categories;
    private final BrandRepository brands;

    public CatalogController(CategoryRepository categories, BrandRepository brands) {
        this.categories = categories;
        this.brands = brands;
    }

    @GetMapping("/api/categories")
    public List<String> categories() {
        return categories.findAll().stream().map(c -> c.getName()).toList();
    }

    @GetMapping("/api/brands")
    public List<String> brands() {
        return brands.findAll().stream().map(b -> b.getName()).sorted().toList();
    }
}
