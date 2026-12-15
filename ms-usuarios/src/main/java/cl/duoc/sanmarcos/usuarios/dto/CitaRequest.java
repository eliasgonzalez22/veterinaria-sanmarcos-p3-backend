package cl.duoc.sanmarcos.usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CitaRequest(
        @Schema(description = "Solo personal: dueno a cuyo nombre se agenda. Si se envia mascotaId, se usa el dueno de la mascota.")
        Long duenoId,
        @Schema(example = "1")
        @NotNull(message = "El servicio es obligatorio") Long servicioId,
        @Schema(example = "1", description = "Mascota registrada del dueno (recomendado)")
        Long mascotaId,
        @Schema(description = "Solo si no se envia mascotaId") @Size(max = 60) String mascotaNombre,
        @Schema(description = "Solo si no se envia mascotaId") @Size(max = 40) String mascotaEspecie,
        @Size(max = 60) String mascotaRaza,
        @Schema(example = "2026-12-20T10:30:00", description = "Bloques de 30 minutos entre 09:00 y 18:30")
        @NotNull(message = "La fecha y hora son obligatorias")
        @Future(message = "La cita debe ser en una fecha futura") LocalDateTime fechaHora,
        @Schema(example = "Control anual y vacuna")
        @Size(max = 255, message = "El motivo admite hasta 255 caracteres") String motivo) {
}
