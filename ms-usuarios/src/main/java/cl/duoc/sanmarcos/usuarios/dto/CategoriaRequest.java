package cl.duoc.sanmarcos.usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
        @Schema(example = "Dermatología")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 40, message = "El nombre debe tener entre 3 y 40 caracteres") String nombre,
        @Schema(example = "Tratamientos de piel y pelaje")
        @Size(max = 150, message = "La descripcion admite hasta 150 caracteres") String descripcion,
        @Schema(description = "Solo al editar: true reactiva la categoria") Boolean activo) {
}
