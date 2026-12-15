package cl.duoc.sanmarcos.usuarios.service;

import cl.duoc.sanmarcos.usuarios.dto.MascotaRequest;
import cl.duoc.sanmarcos.usuarios.dto.MascotaResponse;
import cl.duoc.sanmarcos.usuarios.exception.RecursoNoEncontradoException;
import cl.duoc.sanmarcos.usuarios.model.Mascota;
import cl.duoc.sanmarcos.usuarios.model.Usuario;
import cl.duoc.sanmarcos.usuarios.repository.MascotaRepository;
import cl.duoc.sanmarcos.usuarios.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MascotaService {
    private final MascotaRepository repo;
    private final UsuarioRepository usuarioRepo;
    private final UsuarioActual usuarioActual;

    public MascotaService(MascotaRepository repo, UsuarioRepository usuarioRepo, UsuarioActual usuarioActual) {
        this.repo = repo;
        this.usuarioRepo = usuarioRepo;
        this.usuarioActual = usuarioActual;
    }

    @Transactional(readOnly = true)
    public List<MascotaResponse> listar(Long duenoId, Authentication auth) {
        Usuario actual = usuarioActual.de(auth);
        List<Mascota> mascotas;
        if (!usuarioActual.esPersonal(actual)) {
            mascotas = repo.findByDuenoIdAndActivoTrueOrderByNombreAsc(actual.getId());
        } else if (duenoId != null) {
            mascotas = repo.findByDuenoIdOrderByNombreAsc(duenoId);
        } else {
            mascotas = repo.findAllByOrderByNombreAsc();
        }
        return mascotas.stream().map(MascotaResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public MascotaResponse obtener(Long id, Authentication auth) {
        return MascotaResponse.desde(buscarConAcceso(id, usuarioActual.de(auth)));
    }

    @Transactional
    public MascotaResponse crear(MascotaRequest req, Authentication auth) {
        Usuario actual = usuarioActual.de(auth);
        Usuario dueno = actual;
        if (usuarioActual.esPersonal(actual)) {
            if (req.duenoId() == null) {
                throw new IllegalArgumentException("Indica el dueno de la mascota");
            }
            dueno = usuarioRepo.findById(req.duenoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Dueno no encontrado"));
        }
        Mascota m = new Mascota();
        m.setDueno(dueno);
        aplicar(m, req);
        return MascotaResponse.desde(repo.save(m));
    }

    @Transactional
    public MascotaResponse actualizar(Long id, MascotaRequest req, Authentication auth) {
        Mascota m = buscarConAcceso(id, usuarioActual.de(auth));
        aplicar(m, req);
        return MascotaResponse.desde(repo.save(m));
    }

    @Transactional
    public void desactivar(Long id, Authentication auth) {
        Mascota m = buscarConAcceso(id, usuarioActual.de(auth));
        m.setActivo(false);
        repo.save(m);
    }

    public Mascota buscarConAcceso(Long id, Usuario actual) {
        Mascota m = repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Mascota no encontrada"));
        if (!usuarioActual.esPersonal(actual) && !m.getDueno().getId().equals(actual.getId())) {
            throw new AccessDeniedException("No tienes permiso para ver esta mascota");
        }
        return m;
    }

    private void aplicar(Mascota m, MascotaRequest req) {
        m.setNombre(req.nombre().trim());
        m.setEspecie(req.especie().trim());
        m.setRaza(limpiar(req.raza()));
        m.setSexo(limpiar(req.sexo()));
        m.setFechaNacimiento(req.fechaNacimiento());
        m.setPesoKg(req.pesoKg());
        m.setObservaciones(limpiar(req.observaciones()));
    }

    private String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
