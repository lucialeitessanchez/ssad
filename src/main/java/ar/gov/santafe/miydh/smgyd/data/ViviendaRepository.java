package ar.gov.santafe.miydh.smgyd.data;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ViviendaRepository extends JpaRepository<Vivienda, Long>, JpaSpecificationExecutor<Vivienda> {
    @Query("SELECT v FROM Vivienda v WHERE v.ficha.id = :fichaId")
    Optional<Vivienda> findByFichaId(@Param("fichaId") int fichaId);
}
