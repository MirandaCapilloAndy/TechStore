package pe.techstore.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import pe.techstore.dto.Dtos.ProductDto;
import pe.techstore.dto.Dtos.ProductRequest;
import pe.techstore.security.AuthUser;
import pe.techstore.service.ProductService;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService products;

    public ProductController(ProductService products) {
        this.products = products;
    }

    @GetMapping
    public List<ProductDto> list() {
        return products.list(false);
    }

    /** Incluye productos ocultos (solo administrador). */
    @GetMapping("/admin")
    public List<ProductDto> listAll() {
        return products.list(true);
    }

    @GetMapping("/{id}")
    public ProductDto get(@PathVariable Long id) {
        return products.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDto create(@Valid @RequestBody ProductRequest req, @AuthenticationPrincipal AuthUser admin) {
        return products.create(req, admin.id());
    }

    @PutMapping("/{id}")
    public ProductDto update(@PathVariable Long id, @Valid @RequestBody ProductRequest req,
                             @AuthenticationPrincipal AuthUser admin) {
        return products.update(id, req, admin.id());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Long id) {
        products.deactivate(id);
    }
}
