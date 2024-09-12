package ar.gov.santafe.miydh.smgyd.data;

import java.time.LocalDate;
import java.util.List;

import ar.gov.santafe.miydh.smgyd.dto.BusquedaSituacionesDTO;

public interface SituacionRepositoryCustom {
    // Define los métodos personalizados aquí
    List<Situacion> findByParametros(BusquedaSituacionesDTO busquedaSituacionesDTO);
   
}
