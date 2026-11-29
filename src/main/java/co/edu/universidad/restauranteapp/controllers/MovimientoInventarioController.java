package co.edu.universidad.restauranteapp.controllers;

import co.edu.universidad.restauranteapp.dto.MovimientoRequest;
import co.edu.universidad.restauranteapp.services.BodegaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/movimientos-inventario")
public class MovimientoInventarioController {
    private final BodegaService service;
    public MovimientoInventarioController(BodegaService service) { this.service = service; }
    @GetMapping public List<BodegaService.MovimientoResponse> listar() { return service.listarMovimientos(); }
    @PostMapping public ResponseEntity<BodegaService.MovimientoResponse> registrar(@Valid @RequestBody MovimientoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrarMovimiento(request));
    }
}
