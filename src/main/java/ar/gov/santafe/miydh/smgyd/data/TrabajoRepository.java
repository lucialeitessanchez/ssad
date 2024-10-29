package ar.gov.santafe.miydh.smgyd.data;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;



public interface TrabajoRepository extends JpaRepository<Trabajo, Long>, JpaSpecificationExecutor<Trabajo> {
    @Query("SELECT t FROM Trabajo t WHERE t.ficha.id = :fichaId")
    Optional<Trabajo> findByFichaId(@Param("fichaId") int fichaId);

    @Query("SELECT t FROM Trabajo t WHERE t.ficha.id = :fichaId")
    List<Trabajo> findAllByFichaId(@Param("fichaId") int idFicha);

}
