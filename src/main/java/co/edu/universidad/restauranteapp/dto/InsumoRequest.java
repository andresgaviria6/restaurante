package co.edu.universidad.restauranteapp.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record InsumoRequest(
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank @Size(max = 12) String unidad,
        @NotNull @DecimalMin("0.000") BigDecimal stockMinimo,
        @NotNull @DecimalMin("0.000") BigDecimal existencia,
        @NotNull @DecimalMin("0.000") BigDecimal costoPromedio
) { }
