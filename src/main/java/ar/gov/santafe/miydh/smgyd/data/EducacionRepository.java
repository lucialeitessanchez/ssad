package ar.gov.santafe.miydh.smgyd.data;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EducacionRepository extends JpaRepository<Educacion, Long>, JpaSpecificationExecutor<Educacion> {

    @Query("SELECT t FROM Educacion t WHERE t.ficha.id = :fichaId")
    Optional<Educacion> findByFichaId(@Param("fichaId") int fichaId);
}
