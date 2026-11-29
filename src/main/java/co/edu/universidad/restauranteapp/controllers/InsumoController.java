package co.edu.universidad.restauranteapp.controllers;

import co.edu.universidad.restauranteapp.dto.InsumoRequest;
import co.edu.universidad.restauranteapp.models.Insumo;
import co.edu.universidad.restauranteapp.services.BodegaService;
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
@RequestMapping("/api/insumos")
public class InsumoController {
    private final BodegaService service;
    public InsumoController(BodegaService service) { this.service = service; }
    @GetMapping public List<Insumo> listar() { return service.listarInsumos(); }
    @PostMapping public ResponseEntity<Insumo> crear(@Valid @RequestBody InsumoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearInsumo(request));
    }
    @PutMapping("/{codigo}") public Insumo actualizar(@PathVariable Long codigo, @Valid @RequestBody InsumoRequest request) {
        return service.actualizarInsumo(codigo, request);
    }
    @DeleteMapping("/{codigo}") public ResponseEntity<Void> desactivar(@PathVariable Long codigo) {
        service.desactivarInsumo(codigo);
        return ResponseEntity.noContent().build();
    }
}
