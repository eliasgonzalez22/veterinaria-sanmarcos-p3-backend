package cl.duoc.sanmarcos.usuarios.service;

import cl.duoc.sanmarcos.usuarios.dto.CategoriaRequest;
import cl.duoc.sanmarcos.usuarios.dto.CategoriaResponse;
import cl.duoc.sanmarcos.usuarios.exception.ConflictoException;
import cl.duoc.sanmarcos.usuarios.exception.RecursoNoEncontradoException;
import cl.duoc.sanmarcos.usuarios.model.Categoria;
import cl.duoc.sanmarcos.usuarios.repository.CategoriaRepository;
import cl.duoc.sanmarcos.usuarios.repository.ServicioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {
    private final CategoriaRepository repo;
    private final ServicioRepository servicioRepo;

    public CategoriaService(CategoriaRepository repo, ServicioRepository servicioRepo) {
        this.repo = repo;
        this.servicioRepo = servicioRepo;
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return repo.findAllByOrderByNombreAsc().stream().map(this::aRespuesta).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse obtener(Long id) {
        return aRespuesta(buscar(id));
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest req) {
        String nombre = req.nombre().trim();
        if (repo.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictoException("Ya existe una categoria llamada " + nombre);
        }
        Categoria c = new Categoria(nombre, limpiar(req.descripcion()));
        return aRespuesta(repo.save(c));
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest req) {
        Categoria c = buscar(id);
        String nombre = req.nombre().trim();
        if (repo.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ConflictoException("Ya existe una categoria llamada " + nombre);
        }
        c.setNombre(nombre);
        c.setDescripcion(limpiar(req.descripcion()));
        if (req.activo() != null) {
            if (!req.activo()) {
                validarSinServiciosActivos(c);
            }
            c.setActivo(req.activo());
        }
        return aRespuesta(repo.save(c));
    }

    @Transactional
    public void desactivar(Long id) {
        Categoria c = buscar(id);
        validarSinServiciosActivos(c);
        c.setActivo(false);
        repo.save(c);
    }

    public Categoria buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Categoria no encontrada"));
    }

    private void validarSinServiciosActivos(Categoria c) {
        long activos = servicioRepo.countByCategoriaIdAndActivoTrue(c.getId());
        if (activos > 0) {
            throw new ConflictoException("No se puede desactivar: la categoria tiene " + activos
                    + " servicio(s) activo(s). Muevelos o desactivalos primero");
        }
    }

    private CategoriaResponse aRespuesta(Categoria c) {
        return CategoriaResponse.desde(c, servicioRepo.countByCategoriaIdAndActivoTrue(c.getId()));
    }

    private String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
