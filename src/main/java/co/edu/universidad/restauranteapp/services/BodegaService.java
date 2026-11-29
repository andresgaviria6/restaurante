package co.edu.universidad.restauranteapp.services;

import co.edu.universidad.restauranteapp.dto.InsumoRequest;
import co.edu.universidad.restauranteapp.dto.MovimientoRequest;
import co.edu.universidad.restauranteapp.dto.RecetaLineaRequest;
import co.edu.universidad.restauranteapp.dto.RecetaResponse;
import co.edu.universidad.restauranteapp.models.DetallePedido;
import co.edu.universidad.restauranteapp.models.Insumo;
import co.edu.universidad.restauranteapp.models.MovimientoInventario;
import co.edu.universidad.restauranteapp.models.Pedido;
import co.edu.universidad.restauranteapp.models.Producto;
import co.edu.universidad.restauranteapp.models.RecetaProducto;
import co.edu.universidad.restauranteapp.repositories.InsumoRepository;
import co.edu.universidad.restauranteapp.repositories.MovimientoInventarioRepository;
import co.edu.universidad.restauranteapp.repositories.ProductoRepository;
import co.edu.universidad.restauranteapp.repositories.RecetaProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class BodegaService {
    private final InsumoRepository insumos;
    private final MovimientoInventarioRepository movimientos;
    private final RecetaProductoRepository recetas;
    private final ProductoRepository productos;

    public BodegaService(InsumoRepository insumos, MovimientoInventarioRepository movimientos,
                         RecetaProductoRepository recetas, ProductoRepository productos) {
        this.insumos = insumos;
        this.movimientos = movimientos;
        this.recetas = recetas;
        this.productos = productos;
    }

    @Transactional(readOnly = true)
    public List<Insumo> listarInsumos() { return insumos.findAll(Sort.by(Sort.Direction.ASC, "nombre")); }

    @Transactional
    public Insumo crearInsumo(InsumoRequest request) {
        var existente = insumos.findByNombreIgnoreCase(request.nombre().trim());
        if (existente.isPresent()) {
            Insumo guardado = existente.get();
            if (guardado.isActivo()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un insumo con ese nombre.");
            guardado.setActivo(true);
            guardado.setUnidad(request.unidad().trim());
            guardado.setStockMinimo(request.stockMinimo());
            return insumos.save(guardado);
        }
        Insumo insumo = new Insumo();
        aplicar(insumo, request);
        return insumos.save(insumo);
    }

    @Transactional
    public Insumo actualizarInsumo(Long codigo, InsumoRequest request) {
        Insumo insumo = obtenerInsumo(codigo);
        insumos.findByNombreIgnoreCase(request.nombre().trim()).ifPresent(otro -> {
            if (!otro.getCodigo().equals(codigo)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un insumo con ese nombre.");
        });
        aplicar(insumo, request);
        return insumos.save(insumo);
    }

    @Transactional
    public void desactivarInsumo(Long codigo) {
        Insumo item = obtenerInsumo(codigo);
        if (recetas.existsByInsumo_Codigo(codigo))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este insumo aparece en una o más recetas. Edita esas recetas antes de eliminarlo.");
        item.setActivo(false);
        insumos.save(item);
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponse> listarMovimientos() {
        return movimientos.findAllByOrderByFechaMovimientoDescCodigoDesc().stream().map(this::movimientoResponse).toList();
    }

    @Transactional
    public MovimientoResponse registrarMovimiento(MovimientoRequest request) {
        Insumo insumo = obtenerInsumo(request.insumoCodigo());
        String type = request.tipo().trim();
        BigDecimal quantity = request.cantidad();
        BigDecimal cost = request.costo();
        boolean applyStock = !Boolean.FALSE.equals(request.aplicarExistencia());
        if (!List.of("Compra", "Pérdida", "Consumo por venta").contains(type))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo de movimiento no válido.");
        if (applyStock && "Compra".equals(type)) {
            BigDecimal oldValue = insumo.getExistencia().multiply(insumo.getCostoPromedio());
            BigDecimal totalQuantity = insumo.getExistencia().add(quantity);
            insumo.setExistencia(totalQuantity);
            if (totalQuantity.signum() > 0) insumo.setCostoPromedio(oldValue.add(cost).divide(totalQuantity, 4, RoundingMode.HALF_UP));
        } else if (applyStock) {
            if (insumo.getExistencia().compareTo(quantity) < 0)
                throw new ResponseStatusException(HttpStatus.CONFLICT, "La cantidad supera la existencia disponible de " + insumo.getNombre() + ".");
            insumo.setExistencia(insumo.getExistencia().subtract(quantity));
            cost = quantity.multiply(insumo.getCostoPromedio()).setScale(2, RoundingMode.HALF_UP);
        }
        insumos.save(insumo);
        MovimientoInventario movement = new MovimientoInventario();
        movement.setInsumo(insumo);
        movement.setTipo(type);
        movement.setCantidad(quantity);
        movement.setCosto(cost);
        movement.setNota(vacioANull(request.nota()));
        movement.setFechaMovimiento(request.fecha());
        return movimientoResponse(movimientos.save(movement));
    }

    @Transactional(readOnly = true)
    public List<RecetaResponse> listarRecetas() {
        return recetas.findAll().stream()
                .sorted(Comparator.comparing((RecetaProducto recipe) -> recipe.getProducto().getNombre(), String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(recipe -> recipe.getInsumo().getNombre(), String.CASE_INSENSITIVE_ORDER))
                .map(this::recetaResponse).toList();
    }

    @Transactional
    public List<RecetaResponse> guardarReceta(Long productoCodigo, List<RecetaLineaRequest> lines) {
        Producto producto = productos.findById(productoCodigo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el producto."));
        if (lines == null || lines.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La receta necesita al menos un insumo.");
        if (lines.stream().map(RecetaLineaRequest::insumoCodigo).distinct().count() != lines.size())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cada insumo debe aparecer una sola vez en la receta.");
        recetas.deleteByProducto_Codigo(productoCodigo);
        List<RecetaProducto> saved = new ArrayList<>();
        for (RecetaLineaRequest line : lines) {
            Insumo insumo = obtenerInsumo(line.insumoCodigo());
            RecetaProducto recipe = new RecetaProducto();
            recipe.setProducto(producto);
            recipe.setInsumo(insumo);
            recipe.setCantidad(line.cantidad());
            saved.add(recetas.save(recipe));
        }
        return saved.stream().map(this::recetaResponse).toList();
    }

    /** Verifica y descuenta las recetas de todos los productos al cerrar una cuenta. */
    @Transactional
    public void consumirParaPedido(Pedido pedido) {
        Map<Long, Consumo> total = new LinkedHashMap<>();
        for (DetallePedido detalle : pedido.getDetalles()) {
            List<RecetaProducto> recipe = recetas.findByProducto_CodigoOrderByCodigoAsc(detalle.getProducto().getCodigo());
            if (recipe.isEmpty()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Define la receta de " + detalle.getNombreProducto() + " antes de cerrar la cuenta.");
            for (RecetaProducto part : recipe) {
                Consumo entry = total.computeIfAbsent(part.getInsumo().getCodigo(), ignored -> new Consumo(part.getInsumo()));
                entry.cantidad = entry.cantidad.add(part.getCantidad().multiply(BigDecimal.valueOf(detalle.getCantidad())));
                entry.productos.add(detalle.getNombreProducto());
            }
        }
        for (Consumo entry : total.values()) {
            if (entry.insumo.getExistencia().compareTo(entry.cantidad) < 0)
                throw new ResponseStatusException(HttpStatus.CONFLICT, "No hay suficiente " + entry.insumo.getNombre() + " para cerrar la cuenta.");
        }
        LocalDateTime now = LocalDateTime.now();
        for (Consumo entry : total.values()) {
            Insumo item = entry.insumo;
            item.setExistencia(item.getExistencia().subtract(entry.cantidad));
            insumos.save(item);
            MovimientoInventario movement = new MovimientoInventario();
            movement.setInsumo(item);
            movement.setTipo("Consumo por venta");
            movement.setCantidad(entry.cantidad);
            movement.setCosto(entry.cantidad.multiply(item.getCostoPromedio()).setScale(2, RoundingMode.HALF_UP));
            movement.setNota("Cuenta #" + pedido.getCodigo() + " · " + String.join(", ", entry.productos));
            movement.setFechaMovimiento(now);
            movimientos.save(movement);
        }
    }

    private Insumo obtenerInsumo(Long codigo) {
        return insumos.findById(codigo).filter(Insumo::isActivo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el insumo activo."));
    }

    private void aplicar(Insumo insumo, InsumoRequest request) {
        insumo.setNombre(request.nombre().trim());
        insumo.setUnidad(request.unidad().trim());
        insumo.setStockMinimo(request.stockMinimo());
        insumo.setExistencia(request.existencia());
        insumo.setCostoPromedio(request.costoPromedio());
        insumo.setActivo(true);
    }

    private MovimientoResponse movimientoResponse(MovimientoInventario movement) {
        return new MovimientoResponse(movement.getCodigo(), movement.getTipo(), movement.getInsumo().getCodigo(), movement.getInsumo().getNombre(),
                movement.getCantidad(), movement.getInsumo().getUnidad(), movement.getCosto(), movement.getNota(), movement.getFechaMovimiento());
    }

    private RecetaResponse recetaResponse(RecetaProducto recipe) {
        return new RecetaResponse(recipe.getProducto().getCodigo(), recipe.getProducto().getNombre(), recipe.getInsumo().getCodigo(), recipe.getInsumo().getNombre(), recipe.getCantidad());
    }

    private String vacioANull(String value) { return value == null || value.isBlank() ? null : value.trim(); }

    private static class Consumo {
        private final Insumo insumo;
        private BigDecimal cantidad = BigDecimal.ZERO;
        private final List<String> productos = new ArrayList<>();
        private Consumo(Insumo insumo) { this.insumo = insumo; }
    }

    public record MovimientoResponse(Long id, String type, Long ingredientId, String ingredientName, BigDecimal quantity,
                                     String unit, BigDecimal cost, String note, LocalDateTime date) { }
}
