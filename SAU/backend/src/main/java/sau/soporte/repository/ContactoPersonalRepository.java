package sau.soporte.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sau.soporte.model.ContactoPersonal;

@Repository
public interface ContactoPersonalRepository extends JpaRepository<ContactoPersonal, Long> {
}
