package sau.soporte.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sau.soporte.model.Guia;

@Repository
public interface GuiaRepository extends JpaRepository<Guia, Long> {
}
