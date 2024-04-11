package ar.gov.santafe.miydh.smgyd.data;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface PersonaConvivienteRepository extends JpaRepository<PersonaConviviente, Long>, JpaSpecificationExecutor<PersonaConviviente> {

    @Query("SELECT pc FROM PersonaConviviente pc WHERE pc.ficha.id = :fichaId")
    List<PersonaConviviente> obtenerConvivientesPorIdFicha(@Param("fichaId") int idFicha);
}
