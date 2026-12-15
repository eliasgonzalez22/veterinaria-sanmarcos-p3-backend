package cl.duoc.sanmarcos.usuarios.service;

import cl.duoc.sanmarcos.usuarios.dto.*;
import cl.duoc.sanmarcos.usuarios.model.*;
import cl.duoc.sanmarcos.usuarios.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReporteService {
    public static final int UMBRAL_LIBRES = 5;
    private static final int DIAS_A_REVISAR = 7;

    private final CitaRepository citaRepo;
    private final AtencionRepository atencionRepo;
    private final MascotaRepository mascotaRepo;
    private final VacunaRepository vacunaRepo;
    private final UsuarioRepository usuarioRepo;

    public ReporteService(CitaRepository citaRepo, AtencionRepository atencionRepo, MascotaRepository mascotaRepo,
                          VacunaRepository vacunaRepo, UsuarioRepository usuarioRepo) {
        this.citaRepo = citaRepo;
        this.atencionRepo = atencionRepo;
        this.mascotaRepo = mascotaRepo;
        this.vacunaRepo = vacunaRepo;
        this.usuarioRepo = usuarioRepo;
    }

    @Transactional(readOnly = true)
    public DisponibilidadResponse disponibilidad(LocalDate fecha) {
        List<Cita> citas = citaRepo.findByFechaHoraBetweenAndEstadoIn(
                fecha.atStartOfDay(), fecha.plusDays(1).atStartOfDay(), CitaService.OCUPAN_HORARIO);
        Set<LocalTime> ocupadas = citas.stream().map(c -> c.getFechaHora().toLocalTime()).collect(Collectors.toSet());
        boolean cerrado = fecha.getDayOfWeek() == DayOfWeek.SUNDAY;
        LocalDateTime ahora = LocalDateTime.now();

        List<DisponibilidadResponse.Bloque> bloques = new ArrayList<>();
        int libres = 0;
        int ocupados = 0;
        for (LocalTime h = CitaService.HORA_APERTURA; !h.isAfter(CitaService.ULTIMO_BLOQUE);
             h = h.plusMinutes(CitaService.MINUTOS_BLOQUE)) {
            String motivo = null;
            if (cerrado) {
                motivo = "CERRADO";
            } else if (ocupadas.contains(h)) {
                motivo = "OCUPADO";
                ocupados++;
            } else if (!fecha.atTime(h).isAfter(ahora)) {
                motivo = "PASADO";
            } else {
                libres++;
            }
            bloques.add(new DisponibilidadResponse.Bloque(h.toString(), motivo == null, motivo));
        }
        int total = bloques.size();
        int porcentaje = cerrado ? 0 : Math.round(ocupados * 100f / total);
        boolean critico = !cerrado && fecha.isAfter(ahora.toLocalDate().minusDays(1)) && libres <= UMBRAL_LIBRES;
        return new DisponibilidadResponse(fecha, cerrado, total, libres, ocupados, porcentaje, critico, bloques);
    }

    @Transactional(readOnly = true)
    public CriticosResponse criticos() {
        LocalDate hoy = LocalDate.now();
        List<DisponibilidadResponse> dias = new ArrayList<>();
        for (LocalDate d = hoy; dias.size() < DIAS_A_REVISAR; d = d.plusDays(1)) {
            if (d.getDayOfWeek() != DayOfWeek.SUNDAY) {
                dias.add(sinBloques(disponibilidad(d)));
            }
        }
        long pendientes = citaRepo.findByFechaHoraBetweenAndEstadoIn(hoy.atStartOfDay(),
                hoy.plusYears(1).atStartOfDay(), List.of(EstadoCita.PENDIENTE)).size();
        List<VacunaResponse> vacunas = HistorialService.vacunasQueVencen(
                vacunaRepo.findByMascotaActivoTrue(), HistorialService.DIAS_AVISO_VACUNA);
        List<CriticosResponse.ControlProximo> controles = atencionRepo
                .findByProximoControlBetweenOrderByProximoControlAsc(hoy, hoy.plusDays(DIAS_A_REVISAR)).stream()
                .filter(a -> a.getMascota().isActivo())
                .map(a -> new CriticosResponse.ControlProximo(a.getMascota().getId(), a.getMascota().getNombre(),
                        a.getMascota().getDueno().getNombre(), a.getProximoControl(), a.getDiagnostico()))
                .toList();
        return new CriticosResponse(UMBRAL_LIBRES, dias, dias.stream().filter(DisponibilidadResponse::critico).toList(),
                pendientes, vacunas, controles);
    }

    @Transactional(readOnly = true)
    public ReporteAtencionesResponse atenciones(LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha desde no puede ser posterior a la fecha hasta");
        }
        LocalDateTime inicio = desde.atStartOfDay();
        LocalDateTime fin = hasta.plusDays(1).atStartOfDay().minusNanos(1);

        List<Atencion> atenciones = atencionRepo.findByFechaBetweenOrderByFechaAsc(inicio, fin);
        List<Cita> citas = citaRepo.findByFechaHoraBetweenOrderByFechaHoraAsc(inicio, fin);
        List<Mascota> nuevas = mascotaRepo.findByFechaRegistroBetweenOrderByFechaRegistroAsc(inicio, fin);

        Map<String, Long> porEstado = new LinkedHashMap<>();
        for (EstadoCita e : EstadoCita.values()) {
            porEstado.put(e.name(), citas.stream().filter(c -> c.getEstado() == e).count());
        }
        List<ReporteAtencionesResponse.Conteo> porServicio = contar(atenciones.stream()
                .map(a -> a.getCita() != null ? a.getCita().getServicio().getNombre() : "Atencion sin cita").toList());
        List<ReporteAtencionesResponse.Conteo> porDia = contar(atenciones.stream()
                .map(a -> a.getFecha().toLocalDate().toString()).toList());
        long ingresos = citas.stream().filter(c -> c.getEstado() == EstadoCita.ATENDIDA)
                .mapToLong(c -> c.getServicio().getPrecio()).sum();
        long duenosNuevos = usuarioRepo.countByRolNombreAndFechaCreacionBetween(RolNombre.DUENO.name(), inicio, fin);

        return new ReporteAtencionesResponse(desde, hasta, atenciones.size(), citas.size(), porEstado, porServicio,
                porDia, nuevas.size(), duenosNuevos, ingresos, nuevas.stream().map(MascotaResponse::desde).toList());
    }

    private List<ReporteAtencionesResponse.Conteo> contar(List<String> valores) {
        Map<String, Long> conteo = valores.stream()
                .collect(Collectors.groupingBy(v -> v, TreeMap::new, Collectors.counting()));
        return conteo.entrySet().stream()
                .map(e -> new ReporteAtencionesResponse.Conteo(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingLong(ReporteAtencionesResponse.Conteo::cantidad).reversed())
                .toList();
    }

    private DisponibilidadResponse sinBloques(DisponibilidadResponse d) {
        return new DisponibilidadResponse(d.fecha(), d.cerrado(), d.total(), d.libres(), d.ocupados(),
                d.porcentajeOcupacion(), d.critico(), List.of());
    }
}
