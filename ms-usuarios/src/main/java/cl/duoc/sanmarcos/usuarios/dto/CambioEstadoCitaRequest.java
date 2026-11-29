package cl.duoc.sanmarcos.usuarios.dto;

import cl.duoc.sanmarcos.usuarios.model.EstadoCita;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record CambioEstadoCitaRequest(
        @Schema(example = "CONFIRMADA")
        @NotNull(message = "El nuevo estado es obligatorio") EstadoCita estado,
        @Schema(description = "Obligatoria solo cuando el estado es REPROGRAMADA", example = "2026-12-10T11:00:00")
        @Future(message = "El nuevo horario debe ser en una fecha futura") LocalDateTime nuevaFechaHora,
        @Size(max = 255) String observacionClinica) {
}
