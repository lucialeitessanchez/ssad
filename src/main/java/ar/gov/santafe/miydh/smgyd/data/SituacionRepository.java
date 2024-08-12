package ar.gov.santafe.miydh.smgyd.data;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

//import ar.gov.santafe.miydh.smgyd.dto.BusquedaSituacionesDTO;

public interface SituacionRepository extends JpaRepository<Situacion, Long>, JpaSpecificationExecutor<Situacion> {
    @Query("SELECT s FROM Situacion s  WHERE s.ficha.id = :fichaId")
    List<Situacion> findAllByFichaId(@Param("fichaId") int fichaId);

    @Query(value = "SELECT s.* FROM situacion s " +
    "LEFT JOIN ficha f ON f.ficha_id = s.ficha_id " +
    "LEFT JOIN persona p ON f.persona_id = p.id " +
    "LEFT JOIN equipo e ON s.equipo_id = e.equipo_id " +
    "LEFT JOIN nomencladora n ON s.motivo_contacto_nomencladora = n.nomencladora_id " +
    "LEFT JOIN localidad l ON p.localidad_real_id = l.localidad_id " +
    "WHERE :parametro", nativeQuery = true)
List<Situacion> findByParametros(@Param("parametro") String parametro);

}
