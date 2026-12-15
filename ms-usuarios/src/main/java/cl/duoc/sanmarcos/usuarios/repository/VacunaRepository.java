package cl.duoc.sanmarcos.usuarios.repository;

import cl.duoc.sanmarcos.usuarios.model.Vacuna;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VacunaRepository extends JpaRepository<Vacuna, Long> {
    List<Vacuna> findByMascotaIdOrderByFechaAplicacionDesc(Long mascotaId);
    List<Vacuna> findByMascotaActivoTrue();
    List<Vacuna> findByMascotaDuenoIdAndMascotaActivoTrue(Long duenoId);
}
