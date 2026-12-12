package pe.techstore.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.techstore.dto.Dtos.*;
import pe.techstore.error.ApiException;
import pe.techstore.model.Enums.MovementType;
import pe.techstore.model.Enums.OrderStatus;
import pe.techstore.model.Order;
import pe.techstore.model.OrderItem;
import pe.techstore.model.OrderStatusHistory;
import pe.techstore.model.Product;
import pe.techstore.model.User;
import pe.techstore.repository.OrderRepository;
import pe.techstore.repository.OrderStatusHistoryRepository;
import pe.techstore.repository.ProductRepository;
import pe.techstore.repository.UserRepository;

@Service
public class OrderService {
    private final OrderRepository orders;
    private final OrderStatusHistoryRepository history;
    private final ProductRepository products;
    private final UserRepository users;
    private final InventoryService inventory;

    public OrderService(OrderRepository orders, OrderStatusHistoryRepository history,
                        ProductRepository products, UserRepository users, InventoryService inventory) {
        this.orders = orders;
        this.history = history;
        this.products = products;
        this.users = users;
        this.inventory = inventory;
    }

    /** Crea el pedido y descuenta el stock en una sola transacción. */
    @Transactional
    public OrderDto create(Long userId, OrderRequest req) {
        User user = users.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Sesión inválida."));

        Map<Long, Integer> wanted = new TreeMap<>();
        req.items().forEach(i -> wanted.merge(i.productId(), i.quantity(), Integer::sum));

        List<Product> locked = products.lockAllById(wanted.keySet());
        if (locked.size() != wanted.size()) {
            throw ApiException.conflict("Algún producto del carrito ya no está disponible.");
        }
        for (Product p : locked) {
            int qty = wanted.get(p.getId());
            if (!p.isActive()) throw ApiException.conflict("“" + p.getName() + "” ya no está disponible.");
            if (p.getStock() <= 0) throw ApiException.conflict("“" + p.getName() + "” se agotó.");
            if (qty > p.getStock()) {
                throw ApiException.conflict("Solo quedan " + p.getStock() + " unidades de “" + p.getName() + "”.");
            }
        }

        Order order = new Order();
        order.setOrderNumber("TS-" + orders.nextOrderNumber());
        order.setUserId(user.getId());
        order.setCustomerName((user.getName() + " " + user.getLastName()).trim());
        order.setCustomerEmail(user.getEmail());
        order.setShippingAddress(req.shippingAddress().trim());
        order.setStatus(OrderStatus.RECEIVED);

        BigDecimal total = BigDecimal.ZERO;
        for (Product p : locked) {
            int qty = wanted.get(p.getId());
            order.getItems().add(new OrderItem(p.getId(), p.getName(), qty, p.getPrice()));
            total = total.add(p.getPrice().multiply(BigDecimal.valueOf(qty)));
        }
        order.setTotal(total);
        orders.saveAndFlush(order);

        for (Product p : locked) {
            inventory.change(p, -wanted.get(p.getId()), MovementType.SALE,
                    "Pedido " + order.getOrderNumber(), order.getId(), user.getId());
        }
        history.save(new OrderStatusHistory(order.getId(), OrderStatus.RECEIVED, user.getId()));
        return toDto(order);
    }

    @Transactional(readOnly = true)
    public List<OrderDto> mine(Long userId) {
        return orders.findByUserIdOrderByCreatedAtDesc(userId).stream().map(OrderService::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<OrderDto> all() {
        return orders.findAllByOrderByCreatedAtDesc().stream().map(OrderService::toDto).toList();
    }

    /** Un pedido cancelado es final; al cancelar se devuelve el stock. */
    @Transactional
    public OrderDto updateStatus(Long orderId, OrderStatus status, Long adminId) {
        Order order = orders.findById(orderId).orElseThrow(() -> ApiException.notFound("Pedido no encontrado."));
        if (order.getStatus() == status) return toDto(order);
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw ApiException.conflict("El pedido ya fue cancelado y no puede cambiar de estado.");
        }

        if (status == OrderStatus.CANCELLED) {
            Map<Long, Integer> qty = new TreeMap<>();
            order.getItems().forEach(i -> qty.merge(i.getProductId(), i.getQuantity(), Integer::sum));
            for (Product p : products.lockAllById(qty.keySet())) {
                inventory.change(p, qty.get(p.getId()), MovementType.CANCELLATION,
                        "Pedido " + order.getOrderNumber() + " cancelado", order.getId(), adminId);
            }
        }
        order.setStatus(status);
        history.save(new OrderStatusHistory(order.getId(), status, adminId));
        return toDto(order);
    }

    private static OrderDto toDto(Order o) {
        List<OrderItemDto> items = o.getItems().stream()
                .map(i -> new OrderItemDto(i.getProductId(), i.getProductName(), i.getQuantity(), i.getUnitPrice()))
                .toList();
        return new OrderDto(o.getId(), o.getOrderNumber(), o.getCustomerEmail(), o.getCustomerName(),
                o.getShippingAddress(), o.getCreatedAt(), o.getStatus(), items, o.getTotal());
    }
}
