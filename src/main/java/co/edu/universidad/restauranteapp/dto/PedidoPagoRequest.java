package co.edu.universidad.restauranteapp.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PedidoPagoRequest(
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotBlank String method,
        @NotNull LocalDateTime date
) { }
