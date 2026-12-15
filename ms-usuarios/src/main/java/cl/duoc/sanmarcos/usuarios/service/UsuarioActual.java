package cl.duoc.sanmarcos.usuarios.service;

import cl.duoc.sanmarcos.usuarios.exception.RecursoNoEncontradoException;
import cl.duoc.sanmarcos.usuarios.model.RolNombre;
import cl.duoc.sanmarcos.usuarios.model.Usuario;
import cl.duoc.sanmarcos.usuarios.repository.UsuarioRepository;
import cl.duoc.sanmarcos.usuarios.security.UsuarioAutenticado;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class UsuarioActual {
    private final UsuarioRepository usuarioRepo;

    public UsuarioActual(UsuarioRepository usuarioRepo) {
        this.usuarioRepo = usuarioRepo;
    }

    public Usuario de(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof UsuarioAutenticado ua) {
            return usuarioRepo.findById(ua.id())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Usuario autenticado no encontrado"));
        }
        throw new AccessDeniedException("Debes iniciar sesion");
    }

    public boolean esPersonal(Usuario u) {
        String rol = u.getRol().getNombre();
        return rol.equals(RolNombre.ADMINISTRADOR.name()) || rol.equals(RolNombre.RECEPCIONISTA.name());
    }

    public boolean esAdministrador(Usuario u) {
        return u.getRol().getNombre().equals(RolNombre.ADMINISTRADOR.name());
    }
}
