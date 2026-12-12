package pe.techstore.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import pe.techstore.model.Enums.MovementType;
import pe.techstore.model.Enums.OrderStatus;
import pe.techstore.model.Enums.Role;

/** Objetos de entrada/salida de la API. Los nombres de campos coinciden con los tipos del frontend. */
public final class Dtos {
    private Dtos() {}

    // ---------- Auth ----------

    public record RegisterRequest(
            @NotBlank String name,
            String lastName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres") String password,
            String phone,
            String company) {}

    public record LoginRequest(@NotBlank String email, @NotBlank String password) {}

    public record UserDto(Long id, String name, String lastName, String email,
                          String phone, String company, Role role) {}

    public record AuthResponse(String token, UserDto user) {}

    // ---------- Catálogo ----------

    public record ProductDto(Long id, String sku, String name, String brand, String category,
                             BigDecimal price, BigDecimal originalPrice, int stock,
                             String description, String image, double rating, long reviews,
                             boolean active) {}

    public record ProductRequest(
            @NotBlank String name,
            @NotBlank String brand,
            @NotBlank String category,
            @NotNull @DecimalMin(value = "0.01", message = "El precio debe ser mayor que 0") BigDecimal price,
            BigDecimal originalPrice,
            @NotNull @Min(value = 0, message = "El stock no puede ser negativo") Integer stock,
            String description,
            @Size(max = 1000, message = "La dirección de la imagen es demasiado larga")
            @Pattern(regexp = "^$|^/\\S*$|^https?://\\S+$",
                    message = "La imagen debe ser una ruta que empiece con / o una URL https://")
            String image) {}

    // ---------- Pedidos ----------

    public record OrderItemRequest(@NotNull Long productId, @Min(1) int quantity) {}

    public record OrderRequest(
            @NotBlank String shippingAddress,
            @NotEmpty @Valid List<OrderItemRequest> items) {}

    public record OrderItemDto(Long productId, String name, int quantity, BigDecimal price) {}

    public record OrderDto(Long id, String number, String customerEmail, String customerName,
                           String address, Instant createdAt, OrderStatus status,
                           List<OrderItemDto> items, BigDecimal total) {}

    public record StatusRequest(@NotNull OrderStatus status) {}

    // ---------- Inventario ----------

    public record AdjustRequest(@NotNull Long productId, int delta, MovementType type, String note) {}

    public record MovementDto(Long id, Long productId, String productName, MovementType type,
                              int quantity, int before, int after, String note,
                              String by, Instant createdAt) {}
}
