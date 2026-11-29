package co.edu.universidad.restauranteapp.repositories;

import co.edu.universidad.restauranteapp.models.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    Optional<Pedido> findByReferenciaLocal(String referenciaLocal);
}
