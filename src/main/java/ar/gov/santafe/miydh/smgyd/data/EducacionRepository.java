package ar.gov.santafe.miydh.smgyd.data;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EducacionRepository extends JpaRepository<Educacion, Long>, JpaSpecificationExecutor<Educacion> {

}
