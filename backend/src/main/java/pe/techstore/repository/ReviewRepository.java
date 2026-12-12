package pe.techstore.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pe.techstore.model.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    /** Devuelve filas [productId, promedio, cantidad]. */
    @Query("select r.productId, avg(r.rating), count(r) from Review r group by r.productId")
    List<Object[]> ratingSummary();
}
