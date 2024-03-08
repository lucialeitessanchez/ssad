package ar.gov.santafe.miydh.smgyd.data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;


public interface FichaRepository extends JpaRepository<Ficha, Long>, JpaSpecificationExecutor<Ficha> {
    //List<Ficha> findByDniContaining(String dni);
    /* para buscar por apellido hay q hacer el join 
    @Query("SELECT e FROM ficha e JOIN e.persona o WHERE o.dni LIKE %:dniSubstring%")
    List<Ficha> findByOtherEntityDniContainingSubstring(@Param("dniSubstring") String dniSubstring);
     */
}
