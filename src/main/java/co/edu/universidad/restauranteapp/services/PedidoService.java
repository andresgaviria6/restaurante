package co.edu.universidad.restauranteapp.services;

import co.edu.universidad.restauranteapp.dto.PedidoLineaRequest;
import co.edu.universidad.restauranteapp.dto.PedidoPagoRequest;
import co.edu.universidad.restauranteapp.dto.PedidoRequest;
import co.edu.universidad.restauranteapp.dto.PedidoResponse;
import co.edu.universidad.restauranteapp.models.DetallePedido;
import co.edu.universidad.restauranteapp.models.Cliente;
import co.edu.universidad.restauranteapp.models.PagoPedido;
import co.edu.universidad.restauranteapp.models.Pedido;
import co.edu.universidad.restauranteapp.models.Producto;
import co.edu.universidad.restauranteapp.repositories.PedidoRepository;
import co.edu.universidad.restauranteapp.repositories.ClienteRepository;
import co.edu.universidad.restauranteapp.repositories.ProductoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class PedidoService {
    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;
    private final BodegaService bodegaService;

    public PedidoService(PedidoRepository pedidoRepository, ProductoRepository productoRepository, ClienteRepository clienteRepository, BodegaService bodegaService) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.clienteRepository = clienteRepository;
        this.bodegaService = bodegaService;
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listar() {
        return pedidoRepository.findAll(Sort.by(Sort.Direction.DESC, "codigo")).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse consultar(Long codigo) {
        return toResponse(obtener(codigo));
    }

    @Transactional
    public PedidoResponse crear(PedidoRequest request) {
        if (request.referenciaLocal() != null && !request.referenciaLocal().isBlank()) {
            var existente = pedidoRepository.findByReferenciaLocal(request.referenciaLocal());
            if (existente.isPresent()) return toResponse(existente.get());
        }
        Pedido pedido = new Pedido();
        aplicar(pedido, request, true);
        pedido = pedidoRepository.save(pedido);
        boolean cuentaCerradaMigrada = pedido.getReferenciaLocal() != null
                && pedido.getReferenciaLocal().startsWith("legacy:")
                && pedido.getEstadoCuenta().startsWith("Cerrada");
        if (cuentaCerradaMigrada) {
            pedido.setInsumosConsumidos(true);
            pedido.setFechaConsumoInsumos(pedido.getFechaCierre());
        } else {
            consumirSiCerrado(pedido);
        }
        return toResponse(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponse actualizar(Long codigo, PedidoRequest request) {
        Pedido pedido = obtener(codigo);
        boolean yaEstabaCerrado = pedido.getEstadoCuenta().startsWith("Cerrada");
        aplicar(pedido, request, false);
        pedido = pedidoRepository.save(pedido);
        if (!yaEstabaCerrado) consumirSiCerrado(pedido);
        return toResponse(pedidoRepository.save(pedido));
    }

    private Pedido obtener(Long codigo) {
        return pedidoRepository.findById(codigo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró la cuenta."));
    }

    private void consumirSiCerrado(Pedido pedido) {
        boolean cerrado = pedido.getEstadoCuenta().startsWith("Cerrada");
        if (cerrado && !pedido.isInsumosConsumidos()) {
            bodegaService.consumirParaPedido(pedido);
            pedido.setInsumosConsumidos(true);
            pedido.setFechaConsumoInsumos(java.time.LocalDateTime.now());
        }
    }

    private void aplicar(Pedido pedido, PedidoRequest request, boolean nuevo) {
        if (request.lineas() == null || request.lineas().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Agrega al menos un producto al pedido.");
        }
        var productosYaEnCuenta = pedido.getDetalles().stream().map(detalle -> detalle.getProducto().getCodigo()).toList();
        pedido.setReferenciaLocal(vacioANull(request.referenciaLocal()));
        pedido.setClienteNombre(request.cliente().trim());
        pedido.setClienteCodigo(request.clienteCodigo());
        Cliente clienteRegistrado = request.clienteCodigo() == null ? null : clienteRepository.findById(request.clienteCodigo()).orElse(null);
        if (clienteRegistrado != null && !clienteRegistrado.getNombre().equalsIgnoreCase(request.cliente().trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cliente registrado seleccionado no coincide con el nombre de la cuenta.");
        }
        pedido.setClienteRegistrado(clienteRegistrado);
        pedido.setTipoAtencion(request.servicio().trim());
        pedido.setEstadoCuenta(request.estadoCuenta().trim());
        pedido.setEstadoPedido(request.estadoPedido().trim());
        pedido.setFechaCreacion(request.fechaCreacion());
        pedido.setFechaUltimoProducto(request.fechaUltimoProducto());
        pedido.setFechaCierre(request.fechaCierre());
        pedido.setFechaActualizacion(java.time.LocalDateTime.now());

        BigDecimal total = BigDecimal.ZERO;
        List<DetallePedido> detalles = new ArrayList<>();
        for (PedidoLineaRequest linea : request.lineas()) {
            if (linea.cantidadPagada() > linea.cantidad()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad pagada no puede superar la cantidad pedida.");
            }
            Producto producto = productoRepository.findById(linea.productoCodigo())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uno de los productos del pedido ya no existe."));
            boolean migracionLocal = request.referenciaLocal() != null && request.referenciaLocal().startsWith("legacy:");
            if (!producto.isDisponible() && !migracionLocal && (nuevo || !productosYaEnCuenta.contains(producto.getCodigo()))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se puede agregar un producto que no está disponible.");
            }
            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setProducto(producto);
            detalle.setNombreProducto(linea.nombre().trim());
            detalle.setCategoriaProducto(vacioANull(linea.categoria()));
            detalle.setCantidad(linea.cantidad());
            detalle.setCantidadPagada(linea.cantidadPagada());
            detalle.setPrecioUnitario(linea.precioUnitario());
            detalle.setNota(vacioANull(linea.nota()));
            detalles.add(detalle);
            total = total.add(linea.precioUnitario().multiply(BigDecimal.valueOf(linea.cantidad())));
        }
        if (request.pagado().compareTo(total) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El valor pagado no puede superar el total del pedido.");
        }
        pedido.setTotal(total);
        pedido.setValorPagado(request.pagado());
        pedido.getDetalles().clear();
        pedido.getDetalles().addAll(detalles);

        pedido.getPagos().clear();
        if (request.pagos() != null) {
            for (PedidoPagoRequest pagoRequest : request.pagos()) {
                if (!List.of("Efectivo", "Transferencia").contains(pagoRequest.method())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona Efectivo o Transferencia como forma de pago.");
                }
                PagoPedido pago = new PagoPedido();
                pago.setPedido(pedido);
                pago.setValor(pagoRequest.amount());
                pago.setMetodo(pagoRequest.method());
                pago.setFechaPago(pagoRequest.date());
                pedido.getPagos().add(pago);
            }
        }
    }

    private PedidoResponse toResponse(Pedido pedido) {
        List<PedidoResponse.Linea> lineas = pedido.getDetalles().stream().map(linea ->
                new PedidoResponse.Linea(linea.getProducto().getCodigo(), linea.getNombreProducto(), linea.getCategoriaProducto(),
                        linea.getCantidad(), linea.getCantidadPagada(), linea.getPrecioUnitario(), linea.getNota())).toList();
        List<PedidoResponse.Pago> pagos = pedido.getPagos().stream().map(pago ->
                new PedidoResponse.Pago(pago.getValor(), pago.getMetodo(), pago.getFechaPago())).toList();
        BigDecimal saldo = pedido.getTotal().subtract(pedido.getValorPagado()).max(BigDecimal.ZERO);
        String estadoPago = saldo.signum() == 0 ? "Pagada" : pedido.getValorPagado().signum() > 0 ? "Pago parcial" : "Pendiente";
        Long clienteCodigo = pedido.getClienteRegistrado() == null ? pedido.getClienteCodigo() : pedido.getClienteRegistrado().getCodigo();
        return new PedidoResponse(pedido.getCodigo(), pedido.getReferenciaLocal(), pedido.getClienteNombre(), clienteCodigo,
                pedido.getClienteRegistrado() != null,
                pedido.getTipoAtencion(), pedido.getEstadoCuenta(), pedido.getEstadoPedido(), pedido.getTotal(), pedido.getValorPagado(),
                saldo, pedido.getFechaCreacion(), pedido.getFechaUltimoProducto(), pedido.getFechaCierre(), pedido.isInsumosConsumidos(),
                pedido.getFechaConsumoInsumos(), lineas, pagos, estadoPago);
    }

    private String vacioANull(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
