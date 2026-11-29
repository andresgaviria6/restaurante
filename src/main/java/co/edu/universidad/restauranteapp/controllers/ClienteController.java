package co.edu.universidad.restauranteapp.controllers;

import co.edu.universidad.restauranteapp.dto.ClienteRequest;
import co.edu.universidad.restauranteapp.models.Cliente;
import co.edu.universidad.restauranteapp.services.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {
    private final ClienteService service;

    public ClienteController(ClienteService service) { this.service = service; }

    @GetMapping
    public List<Cliente> listar() { return service.listar(); }

    @PostMapping
    public ResponseEntity<Cliente> crear(@Valid @RequestBody ClienteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @PutMapping("/{codigo}")
    public Cliente actualizar(@PathVariable Long codigo, @Valid @RequestBody ClienteRequest request) {
        return service.actualizar(codigo, request);
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> desactivar(@PathVariable Long codigo) {
        service.desactivar(codigo);
        return ResponseEntity.noContent().build();
    }
}
