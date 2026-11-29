package co.edu.universidad.restauranteapp.repositories;

import co.edu.universidad.restauranteapp.models.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    List<Cliente> findByActivoTrueOrderByNombreAsc();
    Optional<Cliente> findByIdentificacionIgnoreCase(String identificacion);
    Optional<Cliente> findByNombreIgnoreCaseAndActivoTrue(String nombre);
    boolean existsByIdentificacionIgnoreCase(String identificacion);
    boolean existsByIdentificacionIgnoreCaseAndCodigoNot(String identificacion, Long codigo);
}
