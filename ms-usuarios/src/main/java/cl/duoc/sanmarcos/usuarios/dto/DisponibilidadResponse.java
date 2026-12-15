package cl.duoc.sanmarcos.usuarios.dto;

import java.time.LocalDate;
import java.util.List;

public record DisponibilidadResponse(LocalDate fecha, boolean cerrado, int total, int libres, int ocupados,
                                     int porcentajeOcupacion, boolean critico, List<Bloque> bloques) {
    public record Bloque(String hora, boolean disponible, String motivo) {
    }
}
