package cl.duoc.sanmarcos.usuarios.repository;

import cl.duoc.sanmarcos.usuarios.model.Atencion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AtencionRepository extends JpaRepository<Atencion, Long> {
    List<Atencion> findByMascotaIdOrderByFechaDesc(Long mascotaId);
    List<Atencion> findByFechaBetweenOrderByFechaAsc(LocalDateTime desde, LocalDateTime hasta);
    boolean existsByCitaId(Long citaId);
    List<Atencion> findByProximoControlBetweenOrderByProximoControlAsc(java.time.LocalDate desde, java.time.LocalDate hasta);
}
