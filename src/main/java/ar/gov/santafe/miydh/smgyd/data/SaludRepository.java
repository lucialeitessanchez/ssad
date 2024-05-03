package ar.gov.santafe.miydh.smgyd.data;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SaludRepository extends JpaRepository<Salud, Long>, JpaSpecificationExecutor<Salud> {

}
