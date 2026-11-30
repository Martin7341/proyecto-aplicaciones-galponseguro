package cl.galponseguro.alertas.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Cuerpo de POST y PUT. El id lo asigna la base de datos. */
public record AlertaRequest(
        @NotBlank(message = "El nombre del galpón es obligatorio")
        String galponNombre,

        double temperatura,

        @Min(value = 0, message = "La humedad mínima es 0")
        @Max(value = 100, message = "La humedad máxima es 100")
        int humedad,

        @NotBlank(message = "El nivel es obligatorio")
        String nivel,

        @NotBlank(message = "La fecha es obligatoria")
        String fecha,

        boolean atendida,

        @Size(max = 100, message = "El responsable admite hasta 100 caracteres")
        String responsable,

        @Size(max = 1000, message = "La acción admite hasta 1000 caracteres")
        String accion
) {
}
