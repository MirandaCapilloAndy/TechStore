package pe.techstore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.techstore.model.OrderStatusHistory;

public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Long> {
}
