package cl.duoc.sanmarcos.usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record MascotaRequest(
        @Schema(description = "Solo RECEPCIONISTA o ADMINISTRADOR: dueno de la mascota. El DUENO la registra a su nombre.")
        Long duenoId,
        @Schema(example = "Luna")
        @NotBlank(message = "El nombre de la mascota es obligatorio")
        @Size(max = 60, message = "El nombre admite hasta 60 caracteres") String nombre,
        @Schema(example = "Perro")
        @NotBlank(message = "La especie es obligatoria")
        @Size(max = 40, message = "La especie admite hasta 40 caracteres") String especie,
        @Schema(example = "Quiltro") @Size(max = 60) String raza,
        @Schema(example = "HEMBRA")
        @Pattern(regexp = "MACHO|HEMBRA", message = "El sexo debe ser MACHO o HEMBRA") String sexo,
        @Schema(example = "2022-03-15")
        @PastOrPresent(message = "La fecha de nacimiento no puede ser futura") LocalDate fechaNacimiento,
        @Schema(example = "12.5")
        @Positive(message = "El peso debe ser mayor que 0") @Max(value = 150, message = "El peso maximo es 150 kg") Double pesoKg,
        @Size(max = 255) String observaciones) {
}
