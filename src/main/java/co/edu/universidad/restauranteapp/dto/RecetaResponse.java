package co.edu.universidad.restauranteapp.dto;

import java.math.BigDecimal;

public record RecetaResponse(Long productoCodigo, String productoNombre, Long insumoCodigo, String insumoNombre, BigDecimal cantidad) { }
