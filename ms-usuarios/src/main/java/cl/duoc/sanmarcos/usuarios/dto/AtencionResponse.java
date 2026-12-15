package cl.duoc.sanmarcos.usuarios.dto;

import cl.duoc.sanmarcos.usuarios.model.Atencion;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record AtencionResponse(Long id, Long mascotaId, Long citaId, String servicioNombre, LocalDateTime fecha,
                               String diagnostico, String tratamiento, String medicamentos, Double pesoKg,
                               LocalDate proximoControl, String registradoPor) {
    public static AtencionResponse desde(Atencion a) {
        return new AtencionResponse(a.getId(), a.getMascota().getId(),
                a.getCita() != null ? a.getCita().getId() : null,
                a.getCita() != null ? a.getCita().getServicio().getNombre() : null,
                a.getFecha(), a.getDiagnostico(), a.getTratamiento(), a.getMedicamentos(), a.getPesoKg(),
                a.getProximoControl(), a.getRegistradoPor().getNombre());
    }
}
