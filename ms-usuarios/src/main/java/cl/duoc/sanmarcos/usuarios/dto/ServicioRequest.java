package cl.duoc.sanmarcos.usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ServicioRequest(
        @Schema(example = "OT010") @NotBlank @Size(max = 20) String codigo,
        @Schema(example = "6") @NotNull(message = "La categoria es obligatoria") Long categoriaId,
        @Schema(example = "Baño medicado") @NotBlank @Size(max = 100) String nombre,
        @Schema(example = "Perro") @NotBlank @Size(max = 40) String especie,
        @Schema(example = "40") @Min(value = 5, message = "La duracion minima es 5 minutos") int duracion,
        @Schema(example = "12000") @Min(value = 0, message = "El precio no puede ser negativo") int precio,
        @Size(max = 255) String obs) {
}
