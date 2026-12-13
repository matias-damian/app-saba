package sac.soporte.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sac.soporte.model.Incidente;

import java.util.List;

public interface IncidenteRepository extends JpaRepository<Incidente, Long>{
    List<Incidente> findAllByOrderByFechaActualizacionDesc();
}
