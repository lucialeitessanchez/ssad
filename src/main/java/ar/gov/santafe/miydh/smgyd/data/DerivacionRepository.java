package ar.gov.santafe.miydh.smgyd.data;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DerivacionRepository extends JpaRepository<Derivacion, Long>, JpaSpecificationExecutor<Derivacion> {

    @Query("SELECT d FROM Derivacion d WHERE d.intervencion.id = :intervencionId")
    List<Derivacion> findAllByIntervencionId(@Param("intervencionId") int intervencionId);
}
