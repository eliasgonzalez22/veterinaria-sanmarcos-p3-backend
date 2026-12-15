package cl.duoc.sanmarcos.usuarios.service;

import cl.duoc.sanmarcos.usuarios.dto.CambioEstadoCitaRequest;
import cl.duoc.sanmarcos.usuarios.dto.CitaRequest;
import cl.duoc.sanmarcos.usuarios.dto.CitaResponse;
import cl.duoc.sanmarcos.usuarios.exception.ConflictoException;
import cl.duoc.sanmarcos.usuarios.exception.RecursoNoEncontradoException;
import cl.duoc.sanmarcos.usuarios.model.*;
import cl.duoc.sanmarcos.usuarios.repository.CitaRepository;
import cl.duoc.sanmarcos.usuarios.repository.MascotaRepository;
import cl.duoc.sanmarcos.usuarios.repository.ServicioRepository;
import cl.duoc.sanmarcos.usuarios.repository.UsuarioRepository;
import cl.duoc.sanmarcos.usuarios.security.UsuarioAutenticado;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class CitaService {
    public static final LocalTime HORA_APERTURA = LocalTime.of(9, 0);
    public static final LocalTime HORA_CIERRE = LocalTime.of(19, 0);
    public static final LocalTime ULTIMO_BLOQUE = LocalTime.of(18, 30);
    public static final int MINUTOS_BLOQUE = 30;
    public static final List<EstadoCita> OCUPAN_HORARIO =
            List.of(EstadoCita.PENDIENTE, EstadoCita.CONFIRMADA, EstadoCita.REPROGRAMADA, EstadoCita.ATENDIDA);

    private final CitaRepository citaRepo;
    private final UsuarioRepository usuarioRepo;
    private final ServicioRepository servicioRepo;
    private final MascotaRepository mascotaRepo;

    public CitaService(CitaRepository citaRepo, UsuarioRepository usuarioRepo, ServicioRepository servicioRepo,
                       MascotaRepository mascotaRepo) {
        this.citaRepo = citaRepo;
        this.usuarioRepo = usuarioRepo;
        this.servicioRepo = servicioRepo;
        this.mascotaRepo = mascotaRepo;
    }

    @Transactional(readOnly = true)
    public List<CitaResponse> listar(Authentication auth) {
        Usuario actual = usuarioAutenticado(auth);
        List<Cita> citas = esPersonal(actual)
                ? citaRepo.findAllByOrderByFechaHoraAsc()
                : citaRepo.findByDuenoIdOrderByFechaHoraAsc(actual.getId());
        return citas.stream().map(CitaResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public CitaResponse obtener(Long id, Authentication auth) {
        Usuario actual = usuarioAutenticado(auth);
        Cita cita = buscarCita(id);
        validarAccesoRegistro(actual, cita);
        return CitaResponse.desde(cita);
    }

    @Transactional
    public CitaResponse crear(CitaRequest req, Authentication auth) {
        Usuario actual = usuarioAutenticado(auth);

        Usuario dueno;
        if (esPersonal(actual) && req.duenoId() != null) {
            dueno = usuarioRepo.findById(req.duenoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Dueno no encontrado"));
        } else {
            dueno = actual;
        }

        Servicio servicio = servicioRepo.findById(req.servicioId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Servicio no encontrado"));
        if (!servicio.isActivo()) {
            throw new IllegalArgumentException("El servicio seleccionado no esta disponible");
        }

        validarHorarioAtencion(req.fechaHora());
        if (citaRepo.existsByFechaHoraAndEstadoIn(req.fechaHora(), OCUPAN_HORARIO)) {
            throw new ConflictoException("Ya existe una cita agendada para esa fecha y hora");
        }

        Cita cita = new Cita();
        if (req.mascotaId() != null) {
            Mascota mascota = mascotaRepo.findById(req.mascotaId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Mascota no encontrada"));
            if (!esPersonal(actual) && !mascota.getDueno().getId().equals(actual.getId())) {
                throw new AccessDeniedException("Solo puedes agendar citas para tus mascotas");
            }
            if (!mascota.isActivo()) {
                throw new IllegalArgumentException("La mascota seleccionada esta dada de baja");
            }
            dueno = mascota.getDueno();
            cita.setMascota(mascota);
            cita.setMascotaNombre(mascota.getNombre());
            cita.setMascotaEspecie(mascota.getEspecie());
            cita.setMascotaRaza(mascota.getRaza());
        } else {
            if (req.mascotaNombre() == null || req.mascotaNombre().isBlank()
                    || req.mascotaEspecie() == null || req.mascotaEspecie().isBlank()) {
                throw new IllegalArgumentException("Selecciona una mascota registrada");
            }
            cita.setMascotaNombre(req.mascotaNombre().trim());
            cita.setMascotaEspecie(req.mascotaEspecie().trim());
            cita.setMascotaRaza(req.mascotaRaza() != null ? req.mascotaRaza().trim() : null);
        }
        cita.setDueno(dueno);
        cita.setServicio(servicio);
        cita.setFechaHora(req.fechaHora());
        cita.setMotivo(req.motivo() != null ? req.motivo().trim() : null);
        cita.setEstado(EstadoCita.PENDIENTE);

        return CitaResponse.desde(citaRepo.save(cita));
    }

    @Transactional
    public CitaResponse cambiarEstado(Long id, CambioEstadoCitaRequest req, Authentication auth) {
        Usuario actual = usuarioAutenticado(auth);
        Cita cita = buscarCita(id);
        validarAccesoRegistro(actual, cita);

        if (cita.getEstado() == EstadoCita.ATENDIDA || cita.getEstado() == EstadoCita.CANCELADA) {
            throw new IllegalArgumentException("No se puede modificar una cita ya " + cita.getEstado().name().toLowerCase());
        }

        if (!esPersonal(actual) && req.estado() != EstadoCita.CANCELADA) {
            throw new AccessDeniedException("Un dueno solo puede cancelar su propia cita");
        }

        if (req.estado() == EstadoCita.REPROGRAMADA) {
            if (req.nuevaFechaHora() == null) {
                throw new IllegalArgumentException("Para reprogramar debes indicar el nuevo horario");
            }
            validarHorarioAtencion(req.nuevaFechaHora());
            if (citaRepo.existsByFechaHoraAndEstadoInAndIdNot(req.nuevaFechaHora(), OCUPAN_HORARIO, cita.getId())) {
                throw new ConflictoException("El nuevo horario ya esta ocupado por otra cita");
            }
            cita.setFechaHora(req.nuevaFechaHora());
        }

        if (req.estado() == EstadoCita.CONFIRMADA
                && citaRepo.existsByFechaHoraAndEstadoInAndIdNot(
                        cita.getFechaHora(), List.of(EstadoCita.CONFIRMADA), cita.getId())) {
            throw new ConflictoException("No se puede confirmar: ya hay una cita confirmada en ese horario");
        }

        cita.setEstado(req.estado());
        if (req.observacionClinica() != null && !req.observacionClinica().isBlank()) {
            cita.setObservacionClinica(req.observacionClinica().trim());
        }

        return CitaResponse.desde(citaRepo.save(cita));
    }

    private Cita buscarCita(Long id) {
        return citaRepo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Cita no encontrada"));
    }

    private Usuario usuarioAutenticado(Authentication auth) {
        if (auth.getPrincipal() instanceof UsuarioAutenticado ua) {
            return usuarioRepo.findById(ua.id())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Usuario autenticado no encontrado"));
        }
        String principal = auth.getName();
        if (principal.matches("\\d+")) {
            return usuarioRepo.findById(Long.parseLong(principal))
                    .orElseThrow(() -> new RecursoNoEncontradoException("Usuario autenticado no encontrado"));
        }
        return usuarioRepo.findByEmail(principal)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario autenticado no encontrado"));
    }

    private boolean esPersonal(Usuario u) {
        String rol = u.getRol().getNombre();
        return rol.equals(RolNombre.ADMINISTRADOR.name()) || rol.equals(RolNombre.RECEPCIONISTA.name());
    }

    public static void validarHorarioAtencion(LocalDateTime fechaHora) {
        if (fechaHora.getDayOfWeek() == java.time.DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("La clinica no atiende los domingos");
        }
        LocalTime hora = fechaHora.toLocalTime();
        if (hora.isBefore(HORA_APERTURA) || hora.isAfter(ULTIMO_BLOQUE)) {
            throw new IllegalArgumentException("El horario de atencion es de 09:00 a 19:00 hrs (ultimo bloque 18:30)");
        }
        if (hora.getMinute() % MINUTOS_BLOQUE != 0 || hora.getSecond() != 0) {
            throw new IllegalArgumentException("Las citas se agendan en bloques de 30 minutos (por ejemplo 10:00 o 10:30)");
        }
    }

    private void validarAccesoRegistro(Usuario actual, Cita cita) {
        if (!esPersonal(actual) && !cita.getDueno().getId().equals(actual.getId())) {
            throw new AccessDeniedException("No tienes permiso para acceder a esta cita");
        }
    }
}
