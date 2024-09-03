package ar.gov.santafe.miydh.smgyd.data;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;



public interface IntervencionRepository extends JpaRepository<Intervencion, Long>, JpaSpecificationExecutor<Intervencion> {
   List<Intervencion> findBySituacion(Situacion situacion);
   List<Intervencion> findBySituacionAndFechaBajaIsNull(Situacion situacion);
}
