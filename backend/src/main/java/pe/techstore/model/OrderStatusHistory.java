package pe.techstore.model;

import jakarta.persistence.*;
import java.time.Instant;
import pe.techstore.model.Enums.OrderStatus;

@Entity
@Table(name = "order_status_history")
public class OrderStatusHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id")
    private Long orderId;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @Column(name = "changed_by")
    private Long changedBy;

    @Column(name = "changed_at", insertable = false, updatable = false)
    private Instant changedAt;

    public OrderStatusHistory() {}

    public OrderStatusHistory(Long orderId, OrderStatus status, Long changedBy) {
        this.orderId = orderId;
        this.status = status;
        this.changedBy = changedBy;
    }

    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public OrderStatus getStatus() { return status; }
    public Long getChangedBy() { return changedBy; }
    public Instant getChangedAt() { return changedAt; }
}
