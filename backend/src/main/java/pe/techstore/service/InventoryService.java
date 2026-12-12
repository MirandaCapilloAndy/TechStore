package pe.techstore.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.techstore.dto.Dtos.AdjustRequest;
import pe.techstore.dto.Dtos.MovementDto;
import pe.techstore.error.ApiException;
import pe.techstore.model.Enums.MovementType;
import pe.techstore.model.Product;
import pe.techstore.model.StockMovement;
import pe.techstore.model.User;
import pe.techstore.repository.ProductRepository;
import pe.techstore.repository.StockMovementRepository;
import pe.techstore.repository.UserRepository;

@Service
public class InventoryService {
    private final StockMovementRepository movements;
    private final ProductRepository products;
    private final UserRepository users;

    public InventoryService(StockMovementRepository movements, ProductRepository products, UserRepository users) {
        this.movements = movements;
        this.products = products;
        this.users = users;
    }

    /** Única vía para modificar el stock: valida, actualiza y deja registro del movimiento. */
    @Transactional
    public void change(Product product, int delta, MovementType type, String note, Long orderId, Long userId) {
        if (delta == 0) {
            throw ApiException.badRequest("La cantidad debe ser un número entero distinto de cero.");
        }
        int before = product.getStock();
        int after = before + delta;
        if (after < 0) {
            throw ApiException.conflict("No hay stock suficiente de “" + product.getName()
                    + "”. Disponible: " + before + ".");
        }
        product.setStock(after);
        movements.save(new StockMovement(product.getId(), orderId, userId, type, delta, before, after, note));
    }

    @Transactional
    public MovementDto adjust(AdjustRequest req, Long adminId) {
        List<Product> locked = products.lockAllById(Set.of(req.productId()));
        if (locked.isEmpty()) throw ApiException.notFound("El producto ya no existe en el catálogo.");
        MovementType type = req.type() != null ? req.type()
                : (req.delta() > 0 ? MovementType.RESTOCK : MovementType.ADJUSTMENT);
        if (type == MovementType.SALE || type == MovementType.CANCELLATION || type == MovementType.INITIAL) {
            throw ApiException.badRequest("Este tipo de movimiento solo lo genera el sistema.");
        }
        Product product = locked.get(0);
        change(product, req.delta(), type, req.note() == null ? "" : req.note().trim(), null, adminId);
        return list(1).get(0);
    }

    @Transactional(readOnly = true)
    public List<MovementDto> list(int limit) {
        List<StockMovement> rows = movements.findAllByOrderByCreatedAtDescIdDesc(
                PageRequest.of(0, Math.max(1, Math.min(limit, 1000))));

        Map<Long, String> productNames = new HashMap<>();
        products.findAllById(rows.stream().map(StockMovement::getProductId).collect(Collectors.toSet()))
                .forEach(p -> productNames.put(p.getId(), p.getName()));

        Map<Long, String> userNames = new HashMap<>();
        users.findAllById(rows.stream().map(StockMovement::getUserId)
                        .filter(java.util.Objects::nonNull).collect(Collectors.toSet()))
                .forEach((User u) -> userNames.put(u.getId(), (u.getName() + " " + u.getLastName()).trim()));

        return rows.stream().map(m -> new MovementDto(
                m.getId(), m.getProductId(), productNames.getOrDefault(m.getProductId(), "Producto eliminado"),
                m.getType(), m.getQuantity(), m.getStockBefore(), m.getStockAfter(), m.getNote(),
                m.getUserId() == null ? "Sistema" : userNames.getOrDefault(m.getUserId(), "Usuario"),
                m.getCreatedAt())).toList();
    }
}
