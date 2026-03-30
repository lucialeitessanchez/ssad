package ar.gov.santafe.miydh.smgyd.data;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ar.gov.santafe.miydh.smgyd.dto.BusquedaSituacionesDTO;
import ar.gov.santafe.miydh.smgyd.dto.EstadisticaDTO;



public interface SituacionRepository extends JpaRepository<Situacion, Long>, SituacionRepositoryCustom{
    @Query("SELECT s FROM Situacion s  WHERE s.ficha.id = :fichaId")
    List<Situacion> findAllByFichaId(@Param("fichaId") int fichaId);
  
  //  List<Situacion> findAllByFichaIdAndFechaBajaIsNull(Ficha fichaId);

    List<Situacion> findByFichaAndMotivoContactoNomencladora(Ficha aFicha, Nomencladora nomen);


    List<Situacion>findByParametros(BusquedaSituacionesDTO busquedaSituacionesDTO);

    @Query("""
        SELECT new ar.gov.santafe.miydh.smgyd.dto.EstadisticaDTO(
            s.genero.descripcion,
            COUNT(s)
        )
        FROM Situacion s
        GROUP BY s.genero.descripcion
    """)
    List<EstadisticaDTO> contarPorGenero();


    @Query("""
        SELECT new ar.gov.santafe.miydh.smgyd.dto.EstadisticaDTO(
            s.departamento.nombre,
            COUNT(s)
        )
        FROM Situacion s
        GROUP BY s.departamento.nombre
    """)
    List<EstadisticaDTO> contarPorDepartamento();
    
}
