package co.edu.universidad.restauranteapp.repositories;

import co.edu.universidad.restauranteapp.models.RecetaProducto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecetaProductoRepository extends JpaRepository<RecetaProducto, Long> {
    List<RecetaProducto> findByProducto_CodigoOrderByCodigoAsc(Long productoCodigo);
    void deleteByProducto_Codigo(Long productoCodigo);
    boolean existsByInsumo_Codigo(Long insumoCodigo);
    boolean existsByProducto_CodigoAndInsumo_Codigo(Long productoCodigo, Long insumoCodigo);
}
