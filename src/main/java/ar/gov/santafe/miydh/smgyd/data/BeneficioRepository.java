package ar.gov.santafe.miydh.smgyd.data;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BeneficioRepository extends JpaRepository<Beneficio, Long>, JpaSpecificationExecutor<Beneficio> {
    @Query("SELECT b FROM Beneficio b WHERE b.ficha.id = :fichaId")
    Optional<Beneficio> findByFichaId(@Param("fichaId") int fichaId);

    @Query("SELECT pc FROM Beneficio b WHERE b.ficha.id = :fichaId")
    List<Beneficio> obtenerBeneficiosPorIdFicha(@Param("fichaId") int idFicha);

}
