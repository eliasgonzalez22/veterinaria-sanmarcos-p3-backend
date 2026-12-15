package cl.duoc.sanmarcos.usuarios.repository;

import cl.duoc.sanmarcos.usuarios.model.Cita;
import cl.duoc.sanmarcos.usuarios.model.EstadoCita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    List<Cita> findAllByOrderByFechaHoraAsc();
    List<Cita> findByDuenoIdOrderByFechaHoraAsc(Long duenoId);
    List<Cita> findByMascotaIdOrderByFechaHoraDesc(Long mascotaId);
    List<Cita> findByFechaHoraBetweenOrderByFechaHoraAsc(LocalDateTime desde, LocalDateTime hasta);
    List<Cita> findByFechaHoraBetweenAndEstadoIn(LocalDateTime desde, LocalDateTime hasta, Collection<EstadoCita> estados);
    boolean existsByFechaHoraAndEstadoIn(LocalDateTime fechaHora, Collection<EstadoCita> estados);
    boolean existsByFechaHoraAndEstadoInAndIdNot(LocalDateTime fechaHora, Collection<EstadoCita> estados, Long id);
}
