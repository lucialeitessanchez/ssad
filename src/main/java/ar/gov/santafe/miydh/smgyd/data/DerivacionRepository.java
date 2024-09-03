package ar.gov.santafe.miydh.smgyd.data;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DerivacionRepository extends JpaRepository<Derivacion, Long>, JpaSpecificationExecutor<Derivacion> {

    List<Derivacion> findBySituacion(Situacion situacion);

    List<Derivacion> findBySituacionAndFechaBajaIsNull(Situacion situacion);
}
