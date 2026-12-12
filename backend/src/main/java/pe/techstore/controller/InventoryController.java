package pe.techstore.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import pe.techstore.dto.Dtos.AdjustRequest;
import pe.techstore.dto.Dtos.MovementDto;
import pe.techstore.security.AuthUser;
import pe.techstore.service.InventoryService;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    private final InventoryService inventory;

    public InventoryController(InventoryService inventory) {
        this.inventory = inventory;
    }

    @GetMapping("/movements")
    public List<MovementDto> movements(@RequestParam(defaultValue = "300") int limit) {
        return inventory.list(limit);
    }

    @PostMapping("/adjust")
    public MovementDto adjust(@Valid @RequestBody AdjustRequest req, @AuthenticationPrincipal AuthUser admin) {
        return inventory.adjust(req, admin.id());
    }
}
