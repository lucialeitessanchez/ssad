package ar.gov.santafe.miydh.smgyd.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.notification.NotificationVariant;

import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.IntegranteEquipo;
import ar.gov.santafe.miydh.smgyd.data.Intervencion;
import ar.gov.santafe.miydh.smgyd.data.IntervencionRepository;
import ar.gov.santafe.miydh.smgyd.data.Situacion;

@Service
public class IntervencionService {
    @Autowired
    private IntervencionRepository ir;

    public boolean crearIntervencion(LocalDate fechaIntervencion,Situacion situacionView, String accionesAseguir, String observaciones, Equipo equipoUsr, IntegranteEquipo integranteEquipoUsr,String tipo) {
        Intervencion aGuardar= new Intervencion(fechaIntervencion,situacionView,accionesAseguir,observaciones,equipoUsr,integranteEquipoUsr,tipo);
        Intervencion guardada=ir.save(aGuardar);
        if(guardada.getIntervencionId()>0){
            return true;
        }else {
            return false;
        }
    }

    public List<Intervencion> obtenerPorSituacion(Situacion Sit){
        return this.ir.findBySituacion(Sit);
    }
    public List<Intervencion> obtenerPorSituacionActivas(Situacion Sit){
        return this.ir.findBySituacionAndFechaBajaIsNull(Sit);
    }
    public void borrar(Intervencion item) {
        // rar.delete(item);
        item.setFechaBaja(LocalDateTime.now());

        if (ir.saveAndFlush(item) == null) {
            Notification notification = new Notification("No se pudo realizar la baja - Verifique", 3000,
                    Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR); // Cambiar el color a verde
            notification.open();
        } else {
            Notification notification = new Notification("Se realizó la baja correctamente", 3000,
                    Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS); // Cambiar el color a verde
            notification.open();
        }
        ;

    }
}
