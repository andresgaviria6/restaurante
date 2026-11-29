package co.edu.universidad.restauranteapp.repositories;

import co.edu.universidad.restauranteapp.models.MovimientoInventario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {
    List<MovimientoInventario> findAllByOrderByFechaMovimientoDescCodigoDesc();
    boolean existsByTipo(String tipo);
}
