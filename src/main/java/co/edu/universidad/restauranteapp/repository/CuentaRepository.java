package co.edu.universidad.restauranteapp.repository;

import co.edu.universidad.restauranteapp.model.Cuenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CuentaRepository extends JpaRepository<Cuenta, Long> {
    List<Cuenta> findAllByOrderByNumberAsc();
    Optional<Cuenta> findByNumber(Integer number);

    @Query("select max(c.number) from Cuenta c")
    Integer findMaxNumber();
}
