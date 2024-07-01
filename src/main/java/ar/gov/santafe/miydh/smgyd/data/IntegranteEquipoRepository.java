package ar.gov.santafe.miydh.smgyd.data;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface IntegranteEquipoRepository extends JpaRepository<IntegranteEquipo, Long>, JpaSpecificationExecutor<IntegranteEquipo> {

}
