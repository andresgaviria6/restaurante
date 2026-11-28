package co.edu.universidad.restauranteapp.controllers;

import co.edu.universidad.restauranteapp.model.Cuenta;
import co.edu.universidad.restauranteapp.repository.CuentaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cuentas")
public class CuentaController {

    private final CuentaRepository cuentaRepository;

    public CuentaController(CuentaRepository cuentaRepository) {
        this.cuentaRepository = cuentaRepository;
    }

    @GetMapping
    public List<Cuenta> listar() {
        return cuentaRepository.findAllByOrderByNumberAsc();
    }

    @GetMapping("/numero/{number}")
    public ResponseEntity<Cuenta> porNumero(@PathVariable Integer number) {
        return cuentaRepository.findByNumber(number)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Cuenta> crear(@RequestBody Cuenta cuenta) {
        Integer max = cuentaRepository.findMaxNumber();
        cuenta.setNumber((max == null ? 42 : max) + 1);
        if (cuenta.getCreatedAt() == null) {
            cuenta.setCreatedAt(java.time.Instant.now().toString());
        }
        cuenta.setUpdatedAt(java.time.Instant.now().toString());
        cuenta.setBalance(Math.max(0, safe(cuenta.getTotal()) - safe(cuenta.getPaid())));
        return ResponseEntity.status(HttpStatus.CREATED).body(cuentaRepository.save(cuenta));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cuenta> actualizar(@PathVariable Long id, @RequestBody Cuenta datos) {
        return cuentaRepository.findById(id).map(cuenta -> {
            cuenta.setCustomer(datos.getCustomer());
            cuenta.setCustomerId(datos.getCustomerId());
            cuenta.setService(datos.getService());
            cuenta.setLines(datos.getLines());
            cuenta.setPayments(datos.getPayments());
            cuenta.setTotal(datos.getTotal());
            cuenta.setPaid(datos.getPaid());
            cuenta.setBalance(Math.max(0, safe(datos.getTotal()) - safe(datos.getPaid())));
            cuenta.setAccountState(datos.getAccountState());
            cuenta.setStatus(datos.getStatus());
            cuenta.setLastProductAt(datos.getLastProductAt());
            cuenta.setClosedAt(datos.getClosedAt());
            cuenta.setUpdatedAt(java.time.Instant.now().toString());
            return ResponseEntity.ok(cuentaRepository.save(cuenta));
        }).orElse(ResponseEntity.notFound().build());
    }

    private double safe(Double value) {
        return value == null ? 0 : value;
    }
}
