package cl.duoc.sanmarcos.usuarios.repository;

import cl.duoc.sanmarcos.usuarios.model.Mascota;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface MascotaRepository extends JpaRepository<Mascota, Long> {
    List<Mascota> findByDuenoIdAndActivoTrueOrderByNombreAsc(Long duenoId);
    List<Mascota> findByDuenoIdOrderByNombreAsc(Long duenoId);
    List<Mascota> findAllByOrderByNombreAsc();
    List<Mascota> findByFechaRegistroBetweenOrderByFechaRegistroAsc(LocalDateTime desde, LocalDateTime hasta);
}
