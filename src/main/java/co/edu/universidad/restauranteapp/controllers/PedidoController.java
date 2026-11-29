package co.edu.universidad.restauranteapp.controllers;

import co.edu.universidad.restauranteapp.dto.PedidoRequest;
import co.edu.universidad.restauranteapp.dto.PedidoResponse;
import co.edu.universidad.restauranteapp.services.PedidoService;
import jakarta.validation.Valid;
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
@RequestMapping("/api/pedidos")
public class PedidoController {
    private final PedidoService service;

    public PedidoController(PedidoService service) { this.service = service; }

    @GetMapping
    public List<PedidoResponse> listar() { return service.listar(); }

    @GetMapping("/{codigo}")
    public PedidoResponse consultar(@PathVariable Long codigo) { return service.consultar(codigo); }

    @PostMapping
    public ResponseEntity<PedidoResponse> crear(@Valid @RequestBody PedidoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @PutMapping("/{codigo}")
    public PedidoResponse actualizar(@PathVariable Long codigo, @Valid @RequestBody PedidoRequest request) {
        return service.actualizar(codigo, request);
    }
}
