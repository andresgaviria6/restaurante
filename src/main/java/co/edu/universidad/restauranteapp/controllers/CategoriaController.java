package co.edu.universidad.restauranteapp.controllers;

import co.edu.universidad.restauranteapp.dto.CategoriaRequest;
import co.edu.universidad.restauranteapp.models.Categoria;
import co.edu.universidad.restauranteapp.services.CategoriaService;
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
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService service;

    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Categoria> listar() {
        return service.listar();
    }

    @GetMapping("/{codigo}")
    public Categoria consultar(@PathVariable Long codigo) {
        return service.consultar(codigo);
    }

    @PostMapping
    public ResponseEntity<Categoria> crear(@Valid @RequestBody CategoriaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @PutMapping("/{codigo}")
    public Categoria actualizar(@PathVariable Long codigo, @Valid @RequestBody CategoriaRequest request) {
        return service.actualizar(codigo, request);
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> desactivar(@PathVariable Long codigo) {
        service.desactivar(codigo);
        return ResponseEntity.noContent().build();
    }
}
