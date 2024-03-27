package ar.gov.santafe.miydh.smgyd.data;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;


public interface TrabajoRepository extends JpaRepository<Trabajo, Long>, JpaSpecificationExecutor<Trabajo> {
    List<Trabajo> findByFichaId(Integer fichaId);

    // Ejemplo de método personalizado para buscar trabajos por tipo de trabajo
    List<Trabajo> findByTipoTrabajo(String tipoTrabajo);

}
