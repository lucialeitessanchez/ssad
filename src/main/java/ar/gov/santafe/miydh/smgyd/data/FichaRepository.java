package ar.gov.santafe.miydh.smgyd.data;

import org.antlr.v4.runtime.atn.SemanticContext.AND;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface FichaRepository extends JpaRepository<Ficha, Long>, JpaSpecificationExecutor<Ficha> {
    @Query("SELECT f FROM Ficha f JOIN f.persona p WHERE p.nrodoc LIKE %:nrodoc%")
    List<Ficha> findByNroDocContaining(@Param("nrodoc") String nrodoc);

    @Query("SELECT f FROM Ficha f JOIN f.persona p WHERE p.apellido LIKE %:apellido%")
    List<Ficha> findByApellidoContaining(@Param("apellido") String apellido);
/*
    @Query("SELECT f FROM Ficha f JOIN f.persona p WHERE p.nrodoc LIKE %:nrodoc% AND f.equipoEquipoId = :integranteEquipo")
    List<Ficha> findByNroDocEquipo(@Param("nrodoc") String nrodoc,@Param("equipoEquipoId") IntegranteEquipo integranteEquipo);
*/
 
}
