package cl.duoc.sanmarcos.usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record AtencionRequest(
        @Schema(description = "Cita que se atiende (opcional). Queda en estado ATENDIDA.", example = "1") Long citaId,
        @Schema(example = "Otitis externa leve")
        @NotBlank(message = "El diagnostico es obligatorio") @Size(max = 500) String diagnostico,
        @Schema(example = "Limpieza de oidos cada 48 h") @Size(max = 500) String tratamiento,
        @Schema(example = "Otomax 5 gotas cada 12 h por 7 dias") @Size(max = 500) String medicamentos,
        @Schema(example = "12.8")
        @Positive(message = "El peso debe ser mayor que 0") @Max(value = 150) Double pesoKg,
        @Schema(example = "2027-01-10")
        @FutureOrPresent(message = "El proximo control no puede ser una fecha pasada") LocalDate proximoControl,
        @Valid List<VacunaRequest> vacunas) {
}
