package cl.duoc.sanmarcos.usuarios.dto;

import cl.duoc.sanmarcos.usuarios.model.Mascota;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record MascotaResponse(Long id, Long duenoId, String duenoNombre, String duenoEmail, String nombre,
                              String especie, String raza, String sexo, LocalDate fechaNacimiento, Double pesoKg,
                              String observaciones, boolean activo, LocalDateTime fechaRegistro) {
    public static MascotaResponse desde(Mascota m) {
        return new MascotaResponse(m.getId(), m.getDueno().getId(), m.getDueno().getNombre(), m.getDueno().getEmail(),
                m.getNombre(), m.getEspecie(), m.getRaza(), m.getSexo(), m.getFechaNacimiento(), m.getPesoKg(),
                m.getObservaciones(), m.isActivo(), m.getFechaRegistro());
    }
}
