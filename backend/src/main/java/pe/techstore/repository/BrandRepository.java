package pe.techstore.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.techstore.model.Brand;

public interface BrandRepository extends JpaRepository<Brand, Integer> {
    Optional<Brand> findByNameIgnoreCase(String name);
}
