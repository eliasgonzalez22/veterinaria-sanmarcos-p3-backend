package cl.duoc.sanmarcos.usuarios.repository;

import cl.duoc.sanmarcos.usuarios.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);
    List<Usuario> findByRolNombreAndActivoTrueOrderByNombreAsc(String rol);
    long countByRolNombreAndFechaCreacionBetween(String rol, java.time.LocalDateTime desde, java.time.LocalDateTime hasta);
}
