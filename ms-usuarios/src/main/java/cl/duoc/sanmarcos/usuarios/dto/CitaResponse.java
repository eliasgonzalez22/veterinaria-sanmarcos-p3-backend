package cl.duoc.sanmarcos.usuarios.dto;

import cl.duoc.sanmarcos.usuarios.model.Cita;
import cl.duoc.sanmarcos.usuarios.model.EstadoCita;

import java.time.LocalDateTime;

public record CitaResponse(
        Long id,
        String comprobante,
        Long duenoId,
        String duenoNombre,
        String duenoEmail,
        Long servicioId,
        String servicioCodigo,
        String servicioNombre,
        int servicioPrecio,
        int servicioDuracion,
        Long mascotaId,
        String mascotaNombre,
        String mascotaEspecie,
        String mascotaRaza,
        LocalDateTime fechaHora,
        String motivo,
        EstadoCita estado,
        String observacionClinica,
        LocalDateTime fechaCreacion) {

    public static String codigoComprobante(Long id) {
        return String.format("VSM-%06d", id);
    }

    public static CitaResponse desde(Cita c) {
        return new CitaResponse(
                c.getId(),
                codigoComprobante(c.getId()),
                c.getDueno().getId(),
                c.getDueno().getNombre(),
                c.getDueno().getEmail(),
                c.getServicio().getId(),
                c.getServicio().getCodigo(),
                c.getServicio().getNombre(),
                c.getServicio().getPrecio(),
                c.getServicio().getDuracion(),
                c.getMascota() != null ? c.getMascota().getId() : null,
                c.getMascotaNombre(),
                c.getMascotaEspecie(),
                c.getMascotaRaza(),
                c.getFechaHora(),
                c.getMotivo(),
                c.getEstado(),
                c.getObservacionClinica(),
                c.getFechaCreacion()
        );
    }
}
