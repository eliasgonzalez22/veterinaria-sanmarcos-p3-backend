package cl.duoc.sanmarcos.usuarios.dto;

import cl.duoc.sanmarcos.usuarios.model.Vacuna;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record VacunaResponse(Long id, Long mascotaId, String mascotaNombre, Long duenoId, String duenoNombre,
                             String nombre, LocalDate fechaAplicacion, LocalDate fechaVencimiento, String lote,
                             long diasParaVencer, String estado) {
    public static VacunaResponse desde(Vacuna v, LocalDate hoy, int diasAviso) {
        long dias = ChronoUnit.DAYS.between(hoy, v.getFechaVencimiento());
        String estado = dias < 0 ? "VENCIDA" : (dias <= diasAviso ? "POR_VENCER" : "VIGENTE");
        return new VacunaResponse(v.getId(), v.getMascota().getId(), v.getMascota().getNombre(),
                v.getMascota().getDueno().getId(), v.getMascota().getDueno().getNombre(), v.getNombre(),
                v.getFechaAplicacion(), v.getFechaVencimiento(), v.getLote(), dias, estado);
    }
}
