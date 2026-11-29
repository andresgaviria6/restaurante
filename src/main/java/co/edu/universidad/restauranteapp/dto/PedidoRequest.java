package co.edu.universidad.restauranteapp.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoRequest(
        @Size(max = 80) String referenciaLocal,
        @NotBlank @Size(max = 120) String cliente,
        Long clienteCodigo,
        @NotBlank @Size(max = 50) String servicio,
        @NotBlank @Size(max = 40) String estadoCuenta,
        @NotBlank @Size(max = 40) String estadoPedido,
        @NotNull @PositiveOrZero BigDecimal pagado,
        @NotNull LocalDateTime fechaCreacion,
        @NotNull LocalDateTime fechaUltimoProducto,
        LocalDateTime fechaCierre,
        @NotEmpty List<@Valid PedidoLineaRequest> lineas,
        List<@Valid PedidoPagoRequest> pagos
) { }
