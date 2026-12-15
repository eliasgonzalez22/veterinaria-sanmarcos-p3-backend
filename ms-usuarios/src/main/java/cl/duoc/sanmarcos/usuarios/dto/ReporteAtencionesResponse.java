package cl.duoc.sanmarcos.usuarios.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record ReporteAtencionesResponse(LocalDate desde, LocalDate hasta, long totalAtenciones,
                                        long totalCitas, Map<String, Long> citasPorEstado,
                                        List<Conteo> atencionesPorServicio, List<Conteo> atencionesPorDia,
                                        long pacientesNuevos, long duenosNuevos, long ingresosAtendidos,
                                        List<MascotaResponse> detallePacientesNuevos) {
    public record Conteo(String nombre, long cantidad) {
    }
}
