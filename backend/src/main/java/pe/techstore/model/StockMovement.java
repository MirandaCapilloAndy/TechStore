package pe.techstore.model;

import jakarta.persistence.*;
import java.time.Instant;
import pe.techstore.model.Enums.MovementType;

@Entity
@Table(name = "stock_movements")
public class StockMovement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id")
    private Long productId;

    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "user_id")
    private Long userId;

    @Enumerated(EnumType.STRING)
    private MovementType type;

    private int quantity;

    @Column(name = "stock_before")
    private int stockBefore;

    @Column(name = "stock_after")
    private int stockAfter;

    private String note = "";

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    public StockMovement() {}

    public StockMovement(Long productId, Long orderId, Long userId, MovementType type,
                         int quantity, int stockBefore, int stockAfter, String note) {
        this.productId = productId;
        this.orderId = orderId;
        this.userId = userId;
        this.type = type;
        this.quantity = quantity;
        this.stockBefore = stockBefore;
        this.stockAfter = stockAfter;
        this.note = note;
    }

    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public Long getOrderId() { return orderId; }
    public Long getUserId() { return userId; }
    public MovementType getType() { return type; }
    public int getQuantity() { return quantity; }
    public int getStockBefore() { return stockBefore; }
    public int getStockAfter() { return stockAfter; }
    public String getNote() { return note; }
    public Instant getCreatedAt() { return createdAt; }
}
