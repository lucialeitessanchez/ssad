package ar.gov.santafe.miydh.smgyd.services;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vaadin.flow.component.notification.Notification;

import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjuntoDTO;
import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.IntegranteEquipo;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.data.Situacion;
import ar.gov.santafe.miydh.smgyd.data.Localidad;
import ar.gov.santafe.miydh.smgyd.data.SituacionRepository;
import ar.gov.santafe.miydh.smgyd.dto.BusquedaSituacionesDTO;

@Service
public class SituacionService {

    @Autowired
    private SituacionRepository sr;

    public boolean crearSituacion(Ficha aFicha, LocalDate aFechaContacto, String aReferencia,
            String aDescripcionSituacion, String aObservaciones, Equipo aEquipo, IntegranteEquipo aIntegranteEquipo,
            Nomencladora aTipoContactoNomencladora, Nomencladora aMotivoContactoNomencladora) {
        Situacion aGuardar = new Situacion(aFicha, aReferencia, aFechaContacto, aDescripcionSituacion, aObservaciones,
                aEquipo, aIntegranteEquipo, aTipoContactoNomencladora, aMotivoContactoNomencladora);
        Situacion guardada = sr.save(aGuardar);
        if (guardada.getSituacionId() > 0) {
            return true;
        } else {
            return false;
        }

    }

    public List<Situacion> obtenerSituacions(int idFicha) {
        return sr.findAllByFichaId(idFicha);
    }

    public void actualizarSituacion(Situacion s) {
        sr.saveAndFlush(s);

    }

    public List<Situacion> obtenerAllSituaciones() {
        return sr.findAll();
    }

    public List<Situacion> obtenerPorParametros(BusquedaSituacionesDTO busquedaSituacionesDTO) {
                 
          return sr.findByParametros(
          busquedaSituacionesDTO.getFicha().intValue(),
          busquedaSituacionesDTO.getEquipo().intValue(),
          busquedaSituacionesDTO.getNrodoc(),
          busquedaSituacionesDTO.getMotivoContactoNomencladora().intValue(),
          busquedaSituacionesDTO.getFechaDesde(),
          busquedaSituacionesDTO.getFechaHasta(),
          busquedaSituacionesDTO.getLocalidad().intValue());
        
    }

    public boolean existeMotivoFicha(Ficha aFicha,Nomencladora motivo) {
        if(sr.findByFichaAndMotivoContactoNomencladora(aFicha,  motivo).size()>0){
            return true;
        } else return false;
    }
    
}