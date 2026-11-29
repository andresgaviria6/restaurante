package co.edu.universidad.restauranteapp.services;

import co.edu.universidad.restauranteapp.dto.CategoriaRequest;
import co.edu.universidad.restauranteapp.models.Categoria;
import co.edu.universidad.restauranteapp.repositories.CategoriaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listar() {
        return repository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
    }

    @Transactional(readOnly = true)
    public Categoria consultar(Long codigo) {
        return repository.findById(codigo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró la categoría."));
    }

    @Transactional
    public Categoria crear(CategoriaRequest request) {
        validarNombreDisponible(request.nombre(), null);
        Categoria categoria = new Categoria();
        categoria.setNombre(request.nombre().trim());
        categoria.setDescripcion(limpiarDescripcion(request.descripcion()));
        if (request.activa() != null) categoria.setActiva(request.activa());
        return repository.save(categoria);
    }

    @Transactional
    public Categoria actualizar(Long codigo, CategoriaRequest request) {
        Categoria categoria = consultar(codigo);
        validarNombreDisponible(request.nombre(), codigo);
        categoria.setNombre(request.nombre().trim());
        categoria.setDescripcion(limpiarDescripcion(request.descripcion()));
        if (request.activa() != null) categoria.setActiva(request.activa());
        return repository.save(categoria);
    }

    @Transactional
    public void desactivar(Long codigo) {
        Categoria categoria = consultar(codigo);
        categoria.setActiva(false);
        repository.save(categoria);
    }

    private void validarNombreDisponible(String nombre, Long codigoActual) {
        boolean yaExiste = codigoActual == null
                ? repository.existsByNombreIgnoreCase(nombre.trim())
                : repository.existsByNombreIgnoreCaseAndCodigoNot(nombre.trim(), codigoActual);
        if (yaExiste) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una categoría con ese nombre.");
        }
    }

    private String limpiarDescripcion(String descripcion) {
        return descripcion == null || descripcion.isBlank() ? null : descripcion.trim();
    }
}
