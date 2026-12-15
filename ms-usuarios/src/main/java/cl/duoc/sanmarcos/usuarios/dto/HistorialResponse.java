package cl.duoc.sanmarcos.usuarios.dto;

import java.util.List;

public record HistorialResponse(MascotaResponse mascota, List<AtencionResponse> atenciones,
                                List<VacunaResponse> vacunas, List<CitaResponse> citas) {
}
