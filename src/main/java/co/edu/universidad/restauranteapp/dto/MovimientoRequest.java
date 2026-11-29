package co.edu.universidad.restauranteapp.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovimientoRequest(
        @NotNull Long insumoCodigo,
        @NotBlank String tipo,
        @NotNull @DecimalMin("0.001") BigDecimal cantidad,
        @NotNull @DecimalMin("0.00") BigDecimal costo,
        @Size(max = 255) String nota,
        @NotNull LocalDateTime fecha,
        Boolean aplicarExistencia
) { }
