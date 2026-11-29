package co.edu.universidad.restauranteapp.controllers;

import co.edu.universidad.restauranteapp.dto.RecetaLineaRequest;
import co.edu.universidad.restauranteapp.dto.RecetaRequest;
import co.edu.universidad.restauranteapp.dto.RecetaResponse;
import co.edu.universidad.restauranteapp.services.BodegaService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/recetas")
public class RecetaController {
    private final BodegaService service;
    public RecetaController(BodegaService service) { this.service = service; }
    @GetMapping public List<RecetaResponse> listar() { return service.listarRecetas(); }
    @PutMapping("/{productoCodigo}") public List<RecetaResponse> guardar(@PathVariable Long productoCodigo, @Valid @RequestBody RecetaRequest request) {
        return service.guardarReceta(productoCodigo, request.lineas());
    }
}
