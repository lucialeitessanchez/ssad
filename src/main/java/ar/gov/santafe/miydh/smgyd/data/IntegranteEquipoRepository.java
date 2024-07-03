package ar.gov.santafe.miydh.smgyd.data;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface IntegranteEquipoRepository extends JpaRepository<IntegranteEquipo, Long>, JpaSpecificationExecutor<IntegranteEquipo> {

    List<IntegranteEquipo> findByEquipoEquipo(Equipo equipoEquipo);

}
