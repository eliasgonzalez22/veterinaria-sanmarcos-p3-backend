package cl.duoc.sanmarcos.usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record VacunaRequest(
        @Schema(example = "Antirrábica")
        @NotBlank(message = "El nombre de la vacuna es obligatorio") @Size(max = 80) String nombre,
        @Schema(example = "2026-12-14")
        @NotNull(message = "La fecha de aplicacion es obligatoria")
        @PastOrPresent(message = "La fecha de aplicacion no puede ser futura") LocalDate fechaAplicacion,
        @Schema(example = "2027-12-14")
        @NotNull(message = "La fecha de vencimiento es obligatoria") LocalDate fechaVencimiento,
        @Schema(example = "L-2291") @Size(max = 40) String lote) {
}
