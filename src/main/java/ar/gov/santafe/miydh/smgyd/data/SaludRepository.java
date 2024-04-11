package ar.gov.santafe.miydh.smgyd.data;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SaludRepository extends JpaRepository<Salud, Long>, JpaSpecificationExecutor<Salud> {
    @Query("SELECT s FROM Salud s WHERE s.ficha.id = :fichaId")
    Optional<Salud> findByFichaId(@Param("fichaId") int fichaId);
}
