package ar.gov.santafe.miydh.smgyd.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.notification.NotificationVariant;

import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjuntoDTO;
import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.IntegranteEquipo;
import ar.gov.santafe.miydh.smgyd.data.Intervencion;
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

    /*public List<Situacion> obtenerSituacionsActivas(Ficha idFicha) {
        return sr.findAllByFichaIdAndFechaBajaIsNull(idFicha);
    }*/

    public void actualizarSituacion(Situacion s) {
        sr.saveAndFlush(s);

    }

    public List<Situacion> obtenerAllSituaciones() {
        return sr.findAll();
    }

    public List<Situacion> obtenerPorParametros(BusquedaSituacionesDTO busquedaSituacionesDTO) {
                 
          return sr.findByParametros(busquedaSituacionesDTO);
        
    }

    public boolean existeMotivoFicha(Ficha aFicha,Nomencladora motivo) {
        if(sr.findByFichaAndMotivoContactoNomencladora(aFicha,  motivo).size()>0){
            return true;
        } else return false;
    }

    public void borrar(Situacion item) {
     
        item.setFechaBaja(LocalDate.now());

        if (sr.saveAndFlush(item) == null) {
            Notification notification = new Notification("No se pudo realizar la baja - Verifique", 3000,
                    Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR); // Cambiar el color a verde
            notification.open();
        } else {
            Notification notification = new Notification("Se realizó la baja correctamente", 3000,
                    Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS); // Cambiar el color a verde
            notification.open();
        };

    }
    
}
