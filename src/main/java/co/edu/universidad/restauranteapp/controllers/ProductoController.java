package co.edu.universidad.restauranteapp.controllers;

import co.edu.universidad.restauranteapp.dto.ProductoRequest;
import co.edu.universidad.restauranteapp.models.Producto;
import co.edu.universidad.restauranteapp.services.ProductoService;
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
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService service;

    public ProductoController(ProductoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Producto> listar() {
        return service.listar();
    }

    @GetMapping("/{codigo}")
    public Producto consultar(@PathVariable Long codigo) {
        return service.consultar(codigo);
    }

    @PostMapping
    public ResponseEntity<Producto> crear(@Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @PutMapping("/{codigo}")
    public Producto actualizar(@PathVariable Long codigo, @Valid @RequestBody ProductoRequest request) {
        return service.actualizar(codigo, request);
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> desactivar(@PathVariable Long codigo) {
        service.desactivar(codigo);
        return ResponseEntity.noContent().build();
    }
}
