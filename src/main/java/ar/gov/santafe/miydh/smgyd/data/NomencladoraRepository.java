package ar.gov.santafe.miydh.smgyd.data;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface NomencladoraRepository extends JpaRepository<Nomencladora, Long>, JpaSpecificationExecutor<Nomencladora> {

    List<Nomencladora> findAllByTipoNomenclador(String aTipoNomenclador);
    Nomencladora findByTipoNomencladorAndDescripcion(String tipoNomenclador, String descripcion);
    
}
