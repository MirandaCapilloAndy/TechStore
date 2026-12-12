package pe.techstore.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pe.techstore.model.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Order> findAllByOrderByCreatedAtDesc();

    /** Siguiente número de pedido, tomado de la secuencia de PostgreSQL (atómica y sin bloqueos). */
    @Query(value = "SELECT nextval('order_number_seq')", nativeQuery = true)
    Number nextOrderNumberValue();

    default long nextOrderNumber() {
        return nextOrderNumberValue().longValue();
    }
}
