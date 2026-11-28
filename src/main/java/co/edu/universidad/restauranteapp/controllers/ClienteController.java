package co.edu.universidad.restauranteapp.controllers;

import co.edu.universidad.restauranteapp.model.Cliente;
import co.edu.universidad.restauranteapp.repository.ClienteRepository;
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

    private final ClienteRepository clienteRepository;

    public ClienteController(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @GetMapping
    public List<Cliente> listar() {
        return clienteRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Cliente cliente) {
        if (clienteRepository.existsByIdentification(cliente.getIdentification())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Ya existe un cliente con esa identificación.");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteRepository.save(cliente));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Cliente datos) {
        if (!clienteRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        boolean duplicado = clienteRepository.findByIdentification(datos.getIdentification())
                .map(otro -> !otro.getId().equals(id))
                .orElse(false);
        if (duplicado) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Ya existe un cliente con esa identificación.");
        }
        Cliente cliente = clienteRepository.findById(id).orElseThrow();
        cliente.setIdentification(datos.getIdentification());
        cliente.setName(datos.getName());
        cliente.setPhone(datos.getPhone());
        cliente.setEmail(datos.getEmail());
        cliente.setAddress(datos.getAddress());
        cliente.setPreferences(datos.getPreferences());
        return ResponseEntity.ok(clienteRepository.save(cliente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!clienteRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        clienteRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
