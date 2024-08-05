package ar.gov.santafe.miydh.smgyd.data;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;



public interface SituacionRepository extends JpaRepository<Situacion, Long>, JpaSpecificationExecutor<Situacion> {
    @Query("SELECT s FROM Situacion s WHERE s.ficha.id = :fichaId")
    List<Situacion> findAllByFichaId(@Param("fichaId") int fichaId);
    List<Situacion> findByFichaAndMotivoContactoNomencladora(Ficha aFicha, Nomencladora nomen);

}
