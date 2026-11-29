package co.edu.universidad.restauranteapp.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record RecetaLineaRequest(
        @NotNull Long insumoCodigo,
        @NotNull @DecimalMin("0.0001") BigDecimal cantidad
) { }
