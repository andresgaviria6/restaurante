package co.edu.universidad.restauranteapp.repositories;

import co.edu.universidad.restauranteapp.models.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCaseAndCodigoNot(String nombre, Long codigo);
}
