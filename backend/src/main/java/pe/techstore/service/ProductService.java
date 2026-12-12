package pe.techstore.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.techstore.dto.Dtos.ProductDto;
import pe.techstore.dto.Dtos.ProductRequest;
import pe.techstore.error.ApiException;
import pe.techstore.model.Brand;
import pe.techstore.model.Category;
import pe.techstore.model.Enums.MovementType;
import pe.techstore.model.Product;
import pe.techstore.repository.BrandRepository;
import pe.techstore.repository.CategoryRepository;
import pe.techstore.repository.ProductRepository;
import pe.techstore.repository.ReviewRepository;

@Service
public class ProductService {
    private final ProductRepository products;
    private final CategoryRepository categories;
    private final BrandRepository brands;
    private final ReviewRepository reviews;
    private final InventoryService inventory;

    public ProductService(ProductRepository products, CategoryRepository categories, BrandRepository brands,
                          ReviewRepository reviews, InventoryService inventory) {
        this.products = products;
        this.categories = categories;
        this.brands = brands;
        this.reviews = reviews;
        this.inventory = inventory;
    }

    @Transactional(readOnly = true)
    public List<ProductDto> list(boolean includeInactive) {
        Map<Long, double[]> ratings = ratings();
        List<Product> rows = includeInactive ? products.findAllByOrderById() : products.findByActiveTrueOrderById();
        return rows.stream().map(p -> toDto(p, ratings)).toList();
    }

    @Transactional(readOnly = true)
    public ProductDto get(Long id) {
        Product p = products.findById(id).filter(Product::isActive)
                .orElseThrow(() -> ApiException.notFound("Producto no encontrado."));
        return toDto(p, ratings());
    }

    @Transactional
    public ProductDto create(ProductRequest req, Long adminId) {
        Product p = new Product();
        p.setSku("TMP-" + UUID.randomUUID());
        apply(p, req);
        p.setStock(0);
        products.saveAndFlush(p);
        p.setSku(p.getCategory().getCodePrefix() + "-" + String.format("%04d", p.getId()));
        if (req.stock() > 0) {
            inventory.change(p, req.stock(), MovementType.INITIAL, "Stock inicial", null, adminId);
        }
        return toDto(p, ratings());
    }

    @Transactional
    public ProductDto update(Long id, ProductRequest req, Long adminId) {
        Product p = products.lockAllById(java.util.Set.of(id)).stream().findFirst()
                .orElseThrow(() -> ApiException.notFound("Producto no encontrado."));
        apply(p, req);
        int delta = req.stock() - p.getStock();
        if (delta != 0) {
            inventory.change(p, delta, MovementType.ADJUSTMENT, "Corrección desde administración", null, adminId);
        }
        return toDto(p, ratings());
    }

    /** No se borra: se oculta del catálogo para conservar el historial de pedidos. */
    @Transactional
    public void deactivate(Long id) {
        Product p = products.findById(id).orElseThrow(() -> ApiException.notFound("Producto no encontrado."));
        p.setActive(false);
    }

    private void apply(Product p, ProductRequest req) {
        Category category = categories.findByNameIgnoreCase(req.category().trim())
                .orElseThrow(() -> ApiException.badRequest("La categoría no existe: " + req.category()));
        Brand brand = brands.findByNameIgnoreCase(req.brand().trim())
                .orElseGet(() -> brands.save(new Brand(req.brand().trim())));
        p.setName(req.name().trim());
        p.setCategory(category);
        p.setBrand(brand);
        p.setPrice(req.price().setScale(2, RoundingMode.HALF_UP));
        BigDecimal original = req.originalPrice() != null ? req.originalPrice() : req.price();
        p.setOriginalPrice(original.setScale(2, RoundingMode.HALF_UP));
        p.setDescription(req.description() == null ? "" : req.description().trim());
        p.setImageUrl(req.image() == null ? "" : req.image().trim());
    }

    private Map<Long, double[]> ratings() {
        Map<Long, double[]> map = new HashMap<>();
        for (Object[] row : reviews.ratingSummary()) {
            map.put((Long) row[0], new double[] {((Number) row[1]).doubleValue(), ((Number) row[2]).doubleValue()});
        }
        return map;
    }

    private static ProductDto toDto(Product p, Map<Long, double[]> ratings) {
        double[] r = ratings.get(p.getId());
        double avg = r == null ? 0 : Math.round(r[0] * 10) / 10.0;
        long count = r == null ? 0 : (long) r[1];
        return new ProductDto(p.getId(), p.getSku(), p.getName(), p.getBrand().getName(),
                p.getCategory().getName(), p.getPrice(), p.getOriginalPrice(), p.getStock(),
                p.getDescription(), p.getImageUrl(), avg, count, p.isActive());
    }
}
