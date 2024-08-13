package ar.gov.santafe.miydh.smgyd.data;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ar.gov.santafe.miydh.smgyd.dto.BusquedaSituacionesDTO;



//import ar.gov.santafe.miydh.smgyd.dto.BusquedaSituacionesDTO;

public interface SituacionRepository extends JpaRepository<Situacion, Long>, SituacionRepositoryCustom{
    @Query("SELECT s FROM Situacion s  WHERE s.ficha.id = :fichaId")
    List<Situacion> findAllByFichaId(@Param("fichaId") int fichaId);


    List<Situacion>findByParametros(BusquedaSituacionesDTO busquedaSituacionesDTO);
    /*
     * @Query(value = "SELECT s.* FROM situacion s " +
     * "LEFT JOIN ficha f ON f.ficha_id = s.ficha_id " +
     * "LEFT JOIN persona p ON f.persona_id = p.id " +
     * "LEFT JOIN equipo e ON s.equipo_id = e.equipo_id " +
     * "LEFT JOIN nomencladora n ON s.motivo_contacto_nomencladora = n.nomencladora_id "
     * +
     * "LEFT JOIN localidad l ON p.localidad_real_id = l.localidad_id " +
     * "WHERE :parametro", nativeQuery = true)
     * List<Situacion> findByParametros(@Param("parametro") String parametro);
     */
    /*
     * @Query("SELECT s FROM situacion s " +
     * "LEFT JOIN s.ficha_id f " +
     * "LEFT JOIN f.persona p " +
     * "LEFT JOIN s.equipo_id e " +
     * "LEFT JOIN s.motivo_contacto_nomencladora n " +
     * "LEFT JOIN p.localidad_real_id l " +
     * "WHERE (:ficha IS NULL OR s.ficha_id = :ficha) " +
     * "AND (:equipo IS NULL OR s.equipo_id = :equipo) " +
     * "AND (:nrodoc IS NULL OR p.nrodoc = :nrodoc) " +
     * "AND (:motivoContactoNomencladora IS NULL OR s.motivo_contacto_nomencladora_id = :motivoContactoNomencladora) "
     * +
     * "AND (:fechaDesde IS NULL OR :fechaHasta IS NULL OR s.fecha_contacto BETWEEN :fechaDesde AND :fechaHasta) "
     * +
     * "AND (:localidad IS NULL OR p.localidad_real_id = :localidad)")
     */
    /*@Query(value = "SELECT s.* FROM situacion s " +
            "LEFT JOIN ficha f ON f.ficha_id = s.ficha_id " +
            "LEFT JOIN persona p ON f.persona_id = p.id " +
            "LEFT JOIN equipo e ON s.equipo_id = e.equipo_id " +
            "LEFT JOIN nomencladora n ON s.motivo_contacto_nomencladora = n.nomencladora_id " +
            "LEFT JOIN localidad l ON p.localidad_real_id = l.localidad_id " +
            "WHERE (:ficha IS NULL OR s.ficha_id = :ficha) " +
            "AND (:equipo IS NULL OR s.equipo_id = :equipo) " +
            "AND (:nrodoc IS NULL OR p.nrodoc = :nrodoc) " +
            "AND (:motivoContactoNomencladora IS NULL OR s.motivo_contacto_nomencladora = :motivoContactoNomencladora) "
            +
            "AND (:fechaDesde IS NULL OR :fechaHasta IS NULL OR s.fecha_contacto BETWEEN :fechaDesde AND :fechaHasta) "
            +
            "AND (:localidad IS NULL OR p.localidad_real_id = :localidad)", nativeQuery = true)
    List<Situacion> findByParametros(
            @Param("ficha") Integer ficha,
            @Param("equipo") Integer equipo,
            @Param("nrodoc") String nrodoc,
            @Param("motivoContactoNomencladora") Integer motivoContactoNomencladora,
            @Param("fechaDesde") LocalDate fechaDesde,
            @Param("fechaHasta") LocalDate fechaHasta,
            @Param("localidad") Integer localidad);
*/
}
