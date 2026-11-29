package co.edu.universidad.restauranteapp.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record RecetaRequest(@NotEmpty List<@Valid RecetaLineaRequest> lineas) { }
