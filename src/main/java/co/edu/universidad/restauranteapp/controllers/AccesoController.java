package co.edu.universidad.restauranteapp.controllers;

import co.edu.universidad.restauranteapp.services.AccesoService;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/acceso")
public class AccesoController {
    private final AccesoService service;
    public AccesoController(AccesoService service) { this.service = service; }

    @GetMapping("/salir")
    public ResponseEntity<Void> salir(HttpSession session) {
        session.invalidate();
        return ResponseEntity.status(HttpStatus.FOUND).header("Location", "/").build();
    }

    @PostMapping("/ingresar")
    public ResponseEntity<?> ingresar(@RequestBody Map<String, String> body, HttpSession session, HttpServletRequest request) {
        String area = body.getOrDefault("area", "");
        if (!area.equals("administracion") && !area.equals("bodega")) return ResponseEntity.badRequest().body(Map.of("message", "Selecciona un área válida."));
        if (!service.validar(area, body.get("contrasena"))) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "La contraseña no es correcta."));
        request.changeSessionId();
        session.setAttribute("ACCESO_" + area.toUpperCase(), true);
        String destino = body.getOrDefault("destino", "/");
        if (!destino.startsWith("/") || destino.startsWith("//")) destino = "/";
        return ResponseEntity.ok(Map.of("destino", destino));
    }

    @PostMapping("/cambiar")
    public ResponseEntity<?> cambiar(@RequestBody Map<String, String> body) {
        if (!service.validar("administracion", body.get("contrasenaActualAdmin")))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "La contraseña actual de Administración no es correcta."));
        String admin = body.getOrDefault("nuevaAdmin", "").trim();
        String adminConfirm = body.getOrDefault("confirmarAdmin", "").trim();
        String bodega = body.getOrDefault("nuevaBodega", "").trim();
        String bodegaConfirm = body.getOrDefault("confirmarBodega", "").trim();
        if (admin.isEmpty() && bodega.isEmpty()) return ResponseEntity.badRequest().body(Map.of("message", "Escribe una nueva contraseña para al menos un área."));
        if ((!admin.isEmpty() && (admin.length() < 4 || !admin.equals(adminConfirm))) || (!bodega.isEmpty() && (bodega.length() < 4 || !bodega.equals(bodegaConfirm))))
            return ResponseEntity.badRequest().body(Map.of("message", "Verifica que las contraseñas tengan al menos 4 caracteres y coincidan con su confirmación."));
        if (!admin.isEmpty()) service.cambiar("administracion", admin);
        if (!bodega.isEmpty()) service.cambiar("bodega", bodega);
        return ResponseEntity.ok(Map.of("message", "Contraseña(s) actualizada(s)."));
    }
}
