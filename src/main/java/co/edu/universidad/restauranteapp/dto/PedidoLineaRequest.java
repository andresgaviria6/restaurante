package co.edu.universidad.restauranteapp.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record PedidoLineaRequest(
        @NotNull Long productoCodigo,
        @NotBlank @Size(max = 120) String nombre,
        @Size(max = 100) String categoria,
        @NotNull @Min(1) Integer cantidad,
        @NotNull @Min(0) Integer cantidadPagada,
        @NotNull @DecimalMin("0.01") BigDecimal precioUnitario,
        @Size(max = 255) String nota
) { }
