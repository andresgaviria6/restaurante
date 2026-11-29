package co.edu.universidad.restauranteapp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotBlank @Size(max = 40) String identificacion,
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank @Size(max = 30) String telefono,
        @NotBlank @Email @Size(max = 150) String correo,
        @Size(max = 255) String direccion,
        @Size(max = 1000) String preferenciasComida
) { }
