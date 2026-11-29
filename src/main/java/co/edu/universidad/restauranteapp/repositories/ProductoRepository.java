package co.edu.universidad.restauranteapp.repositories;

import co.edu.universidad.restauranteapp.models.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCaseAndCodigoNot(String nombre, Long codigo);
}
