package co.edu.universidad.restauranteapp.repository;

import co.edu.universidad.restauranteapp.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Optional<Cliente> findByIdentification(String identification);
    boolean existsByIdentification(String identification);
}
