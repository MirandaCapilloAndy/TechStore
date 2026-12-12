package pe.techstore.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import pe.techstore.dto.Dtos.OrderDto;
import pe.techstore.dto.Dtos.OrderRequest;
import pe.techstore.dto.Dtos.StatusRequest;
import pe.techstore.security.AuthUser;
import pe.techstore.service.OrderService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orders;

    public OrderController(OrderService orders) {
        this.orders = orders;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDto create(@Valid @RequestBody OrderRequest req, @AuthenticationPrincipal AuthUser user) {
        return orders.create(user.id(), req);
    }

    @GetMapping("/mine")
    public List<OrderDto> mine(@AuthenticationPrincipal AuthUser user) {
        return orders.mine(user.id());
    }

    @GetMapping
    public List<OrderDto> all() {
        return orders.all();
    }

    @PatchMapping("/{id}/status")
    public OrderDto updateStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest req,
                                 @AuthenticationPrincipal AuthUser admin) {
        return orders.updateStatus(id, req.status(), admin.id());
    }
}
