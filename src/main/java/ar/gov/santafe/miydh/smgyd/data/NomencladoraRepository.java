package ar.gov.santafe.miydh.smgyd.data;


import java.util.List;

import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface NomencladoraRepository extends JpaRepository<Nomencladora, Long>, JpaSpecificationExecutor<Nomencladora> {

    List<Nomencladora> findAllByTipoNomenclador(String aTipoNomenclador);
}
