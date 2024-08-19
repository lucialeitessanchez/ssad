package ar.gov.santafe.miydh.smgyd.data;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ar.gov.santafe.miydh.smgyd.data.User;


public interface IntegranteEquipoRepository extends JpaRepository<IntegranteEquipo, Long>, JpaSpecificationExecutor<IntegranteEquipo> {

    List<IntegranteEquipo> findByEquipoEquipo(Equipo equipoEquipo);
    
    List<IntegranteEquipo> findByEquipoEquipoAndFechaBajaIsNull(Equipo equipoEquipo);
    List<IntegranteEquipo> findOneByUser(User user);    
}
