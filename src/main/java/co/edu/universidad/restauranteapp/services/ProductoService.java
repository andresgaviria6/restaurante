package co.edu.universidad.restauranteapp.services;

import co.edu.universidad.restauranteapp.dto.ProductoRequest;
import co.edu.universidad.restauranteapp.models.Categoria;
import co.edu.universidad.restauranteapp.models.Producto;
import co.edu.universidad.restauranteapp.repositories.CategoriaRepository;
import co.edu.universidad.restauranteapp.repositories.ProductoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<Producto> listar() {
        return productoRepository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
    }

    @Transactional(readOnly = true)
    public Producto consultar(Long codigo) {
        return productoRepository.findById(codigo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el producto."));
    }

    @Transactional
    public Producto crear(ProductoRequest request) {
        validarNombreDisponible(request.nombre(), null);
        Producto producto = new Producto();
        aplicarDatos(producto, request);
        return productoRepository.save(producto);
    }

    @Transactional
    public Producto actualizar(Long codigo, ProductoRequest request) {
        Producto producto = consultar(codigo);
        validarNombreDisponible(request.nombre(), codigo);
        aplicarDatos(producto, request);
        return productoRepository.save(producto);
    }

    @Transactional
    public void desactivar(Long codigo) {
        Producto producto = consultar(codigo);
        producto.setDisponible(false);
        productoRepository.save(producto);
    }

    private void aplicarDatos(Producto producto, ProductoRequest request) {
        Categoria categoria = categoriaRepository.findById(request.categoriaCodigo())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoría seleccionada no existe."));
        if (!categoria.isActiva()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pueden agregar productos a una categoría inactiva.");
        }
        producto.setNombre(request.nombre().trim());
        producto.setDescripcion(request.descripcion() == null || request.descripcion().isBlank() ? null : request.descripcion().trim());
        producto.setPrecioEstandar(request.precioEstandar());
        producto.setCategoria(categoria);
        if (request.disponible() != null) producto.setDisponible(request.disponible());
    }

    private void validarNombreDisponible(String nombre, Long codigoActual) {
        boolean yaExiste = codigoActual == null
                ? productoRepository.existsByNombreIgnoreCase(nombre.trim())
                : productoRepository.existsByNombreIgnoreCaseAndCodigoNot(nombre.trim(), codigoActual);
        if (yaExiste) throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un producto con ese nombre.");
    }
}
