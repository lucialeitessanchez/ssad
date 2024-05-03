package ar.gov.santafe.miydh.smgyd.data;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RedAfectivaRepository extends JpaRepository<RedAfectiva, Long>, JpaSpecificationExecutor<RedAfectiva> {
    @Query("SELECT ra FROM RedAfectiva ra WHERE ra.ficha.id = :fichaId")
    List<RedAfectiva> obtenerRAPorIdFicha(@Param("fichaId") int idFicha);
}
