package co.edu.universidad.restauranteapp.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductoRequest(
        @NotBlank(message = "El nombre del producto es obligatorio.")
        @Size(max = 120, message = "El nombre no puede superar 120 caracteres.")
        String nombre,

        @Size(max = 500, message = "La descripción no puede superar 500 caracteres.")
        String descripcion,

        @NotNull(message = "El precio estándar es obligatorio.")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor que cero.")
        BigDecimal precioEstandar,

        @NotNull(message = "Selecciona una categoría.")
        Long categoriaCodigo,

        Boolean disponible
) {
}
