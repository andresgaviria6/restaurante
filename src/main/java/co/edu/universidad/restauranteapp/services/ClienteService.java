package co.edu.universidad.restauranteapp.services;

import co.edu.universidad.restauranteapp.dto.ClienteRequest;
import co.edu.universidad.restauranteapp.models.Cliente;
import co.edu.universidad.restauranteapp.repositories.ClienteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ClienteService {
    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<Cliente> listar() { return repository.findByActivoTrueOrderByNombreAsc(); }

    @Transactional
    public Cliente crear(ClienteRequest request) {
        validarIdentificacion(request.identificacion(), null);
        Cliente cliente = new Cliente();
        aplicar(cliente, request);
        return repository.save(cliente);
    }

    @Transactional
    public Cliente actualizar(Long codigo, ClienteRequest request) {
        Cliente cliente = repository.findById(codigo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el cliente."));
        validarIdentificacion(request.identificacion(), codigo);
        aplicar(cliente, request);
        return repository.save(cliente);
    }

    @Transactional
    public void desactivar(Long codigo) {
        Cliente cliente = repository.findById(codigo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el cliente."));
        cliente.setActivo(false);
        repository.save(cliente);
    }

    private void aplicar(Cliente cliente, ClienteRequest request) {
        cliente.setIdentificacion(request.identificacion().trim());
        cliente.setNombre(request.nombre().trim());
        cliente.setTelefono(request.telefono().trim());
        cliente.setCorreo(request.correo().trim());
        cliente.setDireccion(vacioANull(request.direccion()));
        cliente.setPreferenciasComida(vacioANull(request.preferenciasComida()));
        cliente.setActivo(true);
    }

    private void validarIdentificacion(String identificacion, Long actual) {
        boolean existe = actual == null
                ? repository.existsByIdentificacionIgnoreCase(identificacion.trim())
                : repository.existsByIdentificacionIgnoreCaseAndCodigoNot(identificacion.trim(), actual);
        if (existe) throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un cliente con esa identificación.");
    }

    private String vacioANull(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
