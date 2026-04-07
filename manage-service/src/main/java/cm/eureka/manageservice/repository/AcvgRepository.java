package cm.eureka.manageservice.repositories;

import cm.eureka.manageservice.entities.Acvg;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AcvgRepository extends JpaRepository<Acvg, Long> {
    Acvg findByNumeroMatricule(String numeroMatricule);
    // Additional query methods can be defined here if needed
}