package cl.duoc.sanmarcos.usuarios.dto;

import java.time.LocalDate;
import java.util.List;

public record CriticosResponse(int umbralLibres, List<DisponibilidadResponse> proximosDias,
                               List<DisponibilidadResponse> diasCriticos, long citasPendientes,
                               List<VacunaResponse> vacunasPorVencer, List<ControlProximo> controlesProximos) {
    public record ControlProximo(Long mascotaId, String mascotaNombre, String duenoNombre, LocalDate fecha,
                                 String diagnostico) {
    }
}
