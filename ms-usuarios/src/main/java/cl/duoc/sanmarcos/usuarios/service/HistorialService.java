package cl.duoc.sanmarcos.usuarios.service;

import cl.duoc.sanmarcos.usuarios.dto.*;
import cl.duoc.sanmarcos.usuarios.exception.RecursoNoEncontradoException;
import cl.duoc.sanmarcos.usuarios.model.*;
import cl.duoc.sanmarcos.usuarios.repository.AtencionRepository;
import cl.duoc.sanmarcos.usuarios.repository.CitaRepository;
import cl.duoc.sanmarcos.usuarios.repository.MascotaRepository;
import cl.duoc.sanmarcos.usuarios.repository.VacunaRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class HistorialService {
    public static final int DIAS_AVISO_VACUNA = 30;

    private final AtencionRepository atencionRepo;
    private final VacunaRepository vacunaRepo;
    private final CitaRepository citaRepo;
    private final MascotaRepository mascotaRepo;
    private final MascotaService mascotaService;
    private final UsuarioActual usuarioActual;

    public HistorialService(AtencionRepository atencionRepo, VacunaRepository vacunaRepo, CitaRepository citaRepo,
                            MascotaRepository mascotaRepo, MascotaService mascotaService, UsuarioActual usuarioActual) {
        this.atencionRepo = atencionRepo;
        this.vacunaRepo = vacunaRepo;
        this.citaRepo = citaRepo;
        this.mascotaRepo = mascotaRepo;
        this.mascotaService = mascotaService;
        this.usuarioActual = usuarioActual;
    }

    @Transactional(readOnly = true)
    public HistorialResponse historial(Long mascotaId, Authentication auth) {
        Mascota mascota = mascotaService.buscarConAcceso(mascotaId, usuarioActual.de(auth));
        LocalDate hoy = LocalDate.now();
        return new HistorialResponse(
                MascotaResponse.desde(mascota),
                atencionRepo.findByMascotaIdOrderByFechaDesc(mascotaId).stream().map(AtencionResponse::desde).toList(),
                vacunaRepo.findByMascotaIdOrderByFechaAplicacionDesc(mascotaId).stream()
                        .map(v -> VacunaResponse.desde(v, hoy, DIAS_AVISO_VACUNA)).toList(),
                citaRepo.findByMascotaIdOrderByFechaHoraDesc(mascotaId).stream().map(CitaResponse::desde).toList());
    }

    @Transactional
    public AtencionResponse registrarAtencion(Long mascotaId, AtencionRequest req, Authentication auth) {
        Usuario actual = exigirPersonal(auth);
        Mascota mascota = mascotaRepo.findById(mascotaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Mascota no encontrada"));

        Atencion atencion = new Atencion();
        atencion.setMascota(mascota);
        atencion.setFecha(LocalDateTime.now());
        atencion.setDiagnostico(req.diagnostico().trim());
        atencion.setTratamiento(limpiar(req.tratamiento()));
        atencion.setMedicamentos(limpiar(req.medicamentos()));
        atencion.setPesoKg(req.pesoKg());
        atencion.setProximoControl(req.proximoControl());
        atencion.setRegistradoPor(actual);

        if (req.citaId() != null) {
            Cita cita = citaRepo.findById(req.citaId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Cita no encontrada"));
            boolean esDeLaMascota = cita.getMascota() != null
                    ? cita.getMascota().getId().equals(mascotaId)
                    : cita.getDueno().getId().equals(mascota.getDueno().getId());
            if (!esDeLaMascota) {
                throw new IllegalArgumentException("La cita no corresponde a esta mascota");
            }
            if (cita.getEstado() == EstadoCita.CANCELADA) {
                throw new IllegalArgumentException("No se puede registrar la atencion de una cita cancelada");
            }
            if (atencionRepo.existsByCitaId(cita.getId())) {
                throw new cl.duoc.sanmarcos.usuarios.exception.ConflictoException("Esa cita ya tiene una atencion registrada");
            }
            cita.setEstado(EstadoCita.ATENDIDA);
            cita.setObservacionClinica(recortar(atencion.getDiagnostico(), 255));
            if (cita.getMascota() == null) {
                cita.setMascota(mascota);
            }
            citaRepo.save(cita);
            atencion.setCita(cita);
        }

        if (req.pesoKg() != null) {
            mascota.setPesoKg(req.pesoKg());
            mascotaRepo.save(mascota);
        }

        Atencion guardada = atencionRepo.save(atencion);
        if (req.vacunas() != null) {
            for (VacunaRequest v : req.vacunas()) {
                guardarVacuna(mascota, v, guardada, actual);
            }
        }
        return AtencionResponse.desde(guardada);
    }

    @Transactional
    public VacunaResponse registrarVacuna(Long mascotaId, VacunaRequest req, Authentication auth) {
        Usuario actual = exigirPersonal(auth);
        Mascota mascota = mascotaRepo.findById(mascotaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Mascota no encontrada"));
        return VacunaResponse.desde(guardarVacuna(mascota, req, null, actual), LocalDate.now(), DIAS_AVISO_VACUNA);
    }

    @Transactional(readOnly = true)
    public List<VacunaResponse> vacunasPorVencer(int dias, Authentication auth) {
        Usuario actual = usuarioActual.de(auth);
        List<Vacuna> vacunas = usuarioActual.esPersonal(actual)
                ? vacunaRepo.findByMascotaActivoTrue()
                : vacunaRepo.findByMascotaDuenoIdAndMascotaActivoTrue(actual.getId());
        return vacunasQueVencen(vacunas, dias);
    }

    public static List<VacunaResponse> vacunasQueVencen(List<Vacuna> vacunas, int dias) {
        LocalDate hoy = LocalDate.now();
        Map<String, Vacuna> ultimaPorMascotaYNombre = new HashMap<>();
        for (Vacuna v : vacunas) {
            String clave = v.getMascota().getId() + "|" + v.getNombre().trim().toLowerCase();
            Vacuna previa = ultimaPorMascotaYNombre.get(clave);
            if (previa == null || v.getFechaAplicacion().isAfter(previa.getFechaAplicacion())) {
                ultimaPorMascotaYNombre.put(clave, v);
            }
        }
        return ultimaPorMascotaYNombre.values().stream()
                .filter(v -> !v.getFechaVencimiento().isAfter(hoy.plusDays(dias)))
                .sorted(Comparator.comparing(Vacuna::getFechaVencimiento))
                .map(v -> VacunaResponse.desde(v, hoy, dias))
                .toList();
    }

    private Vacuna guardarVacuna(Mascota mascota, VacunaRequest req, Atencion atencion, Usuario actual) {
        if (!req.fechaVencimiento().isAfter(req.fechaAplicacion())) {
            throw new IllegalArgumentException("El vencimiento de la vacuna debe ser posterior a su aplicacion");
        }
        Vacuna v = new Vacuna();
        v.setMascota(mascota);
        v.setAtencion(atencion);
        v.setNombre(req.nombre().trim());
        v.setFechaAplicacion(req.fechaAplicacion());
        v.setFechaVencimiento(req.fechaVencimiento());
        v.setLote(limpiar(req.lote()));
        v.setRegistradoPor(actual);
        return vacunaRepo.save(v);
    }

    private Usuario exigirPersonal(Authentication auth) {
        Usuario actual = usuarioActual.de(auth);
        if (!usuarioActual.esPersonal(actual)) {
            throw new AccessDeniedException("Solo el personal de la clinica registra atenciones y vacunas");
        }
        return actual;
    }

    private String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    private String recortar(String texto, int max) {
        return texto.length() <= max ? texto : texto.substring(0, max);
    }
}
