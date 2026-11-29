package co.edu.universidad.restauranteapp.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Cuenta o pedido de un cliente en el restaurante. */
@Entity
@Table(name = "pedidos", uniqueConstraints = @UniqueConstraint(name = "uk_pedidos_referencia_local", columnNames = "referencia_local"))
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long codigo;

    @Column(name = "referencia_local", length = 80)
    private String referenciaLocal;

    @Column(name = "cliente_nombre", nullable = false, length = 120)
    private String clienteNombre;

    @Column(name = "cliente_codigo")
    private Long clienteCodigo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cliente_registrado_codigo")
    private Cliente clienteRegistrado;

    @Column(name = "tipo_atencion", nullable = false, length = 50)
    private String tipoAtencion;

    @Column(name = "estado_cuenta", nullable = false, length = 40)
    private String estadoCuenta;

    @Column(name = "estado_pedido", nullable = false, length = 40)
    private String estadoPedido;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(name = "valor_pagado", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorPagado = BigDecimal.ZERO;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_ultimo_producto", nullable = false)
    private LocalDateTime fechaUltimoProducto;

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    @Column(name = "insumos_consumidos", nullable = false)
    private boolean insumosConsumidos;

    @Column(name = "fecha_consumo_insumos")
    private LocalDateTime fechaConsumoInsumos;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("codigo ASC")
    private List<DetallePedido> detalles = new ArrayList<>();

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("codigo ASC")
    private List<PagoPedido> pagos = new ArrayList<>();

    public Long getCodigo() { return codigo; }
    public void setCodigo(Long codigo) { this.codigo = codigo; }
    public String getReferenciaLocal() { return referenciaLocal; }
    public void setReferenciaLocal(String referenciaLocal) { this.referenciaLocal = referenciaLocal; }
    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }
    public Long getClienteCodigo() { return clienteCodigo; }
    public void setClienteCodigo(Long clienteCodigo) { this.clienteCodigo = clienteCodigo; }
    public Cliente getClienteRegistrado() { return clienteRegistrado; }
    public void setClienteRegistrado(Cliente clienteRegistrado) { this.clienteRegistrado = clienteRegistrado; }
    public String getTipoAtencion() { return tipoAtencion; }
    public void setTipoAtencion(String tipoAtencion) { this.tipoAtencion = tipoAtencion; }
    public String getEstadoCuenta() { return estadoCuenta; }
    public void setEstadoCuenta(String estadoCuenta) { this.estadoCuenta = estadoCuenta; }
    public String getEstadoPedido() { return estadoPedido; }
    public void setEstadoPedido(String estadoPedido) { this.estadoPedido = estadoPedido; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public BigDecimal getValorPagado() { return valorPagado; }
    public void setValorPagado(BigDecimal valorPagado) { this.valorPagado = valorPagado; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public LocalDateTime getFechaUltimoProducto() { return fechaUltimoProducto; }
    public void setFechaUltimoProducto(LocalDateTime fechaUltimoProducto) { this.fechaUltimoProducto = fechaUltimoProducto; }
    public LocalDateTime getFechaCierre() { return fechaCierre; }
    public void setFechaCierre(LocalDateTime fechaCierre) { this.fechaCierre = fechaCierre; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
    public boolean isInsumosConsumidos() { return insumosConsumidos; }
    public void setInsumosConsumidos(boolean insumosConsumidos) { this.insumosConsumidos = insumosConsumidos; }
    public LocalDateTime getFechaConsumoInsumos() { return fechaConsumoInsumos; }
    public void setFechaConsumoInsumos(LocalDateTime fechaConsumoInsumos) { this.fechaConsumoInsumos = fechaConsumoInsumos; }
    public List<DetallePedido> getDetalles() { return detalles; }
    public List<PagoPedido> getPagos() { return pagos; }
}
