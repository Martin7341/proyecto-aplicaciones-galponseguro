package cl.galponseguro.galpones.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Cuerpo de POST y PUT. El id lo asigna la base de datos. */
public record GalponRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres")
        String nombre,

        @DecimalMin(value = "-10.0", message = "La temperatura mínima es -10")
        @DecimalMax(value = "60.0", message = "La temperatura máxima es 60")
        double temperatura,

        @Min(value = 0, message = "La humedad mínima es 0")
        @Max(value = 100, message = "La humedad máxima es 100")
        int humedad
) {
}
