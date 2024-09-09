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
import ar.gov.santafe.miydh.smgyd.data.Intervencion;
import ar.gov.santafe.miydh.smgyd.data.Situacion;
import ar.gov.santafe.miydh.smgyd.data.Derivacion;
import ar.gov.santafe.miydh.smgyd.data.DerivacionRepository;

@Service
public class DerivacionService {

    @Autowired
    private DerivacionRepository dr;

    public boolean crearDerivacion(LocalDate aFechaDerivacion, LocalDateTime aFechaAlta,
            String aMotivo, Equipo aEquipoIdOrigen, Equipo aEquipoIdDestino,
            String aInstitucionDestino,Situacion aSituacion) {
        Derivacion aGuardar = new Derivacion(aFechaDerivacion, aFechaAlta, aMotivo,
                aEquipoIdOrigen, aEquipoIdDestino, aInstitucionDestino,aSituacion);
        Derivacion guardada = dr.save(aGuardar);
        if (guardada.getDerivacionId() > 0) {
            return true;
        } else {
            return false;
        }

    }

    /*
     * public Beneficio obtenerPorFicha(Integer fichaId) { //esto es para
     * beneficioService.obtenerFicha(fichaId)- this.poblarComponente(beneficioView)
     * Optional<Beneficio> beneficioOpt = br.findByFichaId(fichaId);
     * Beneficio result=new Beneficio();
     * try{
     * result=beneficioOpt.get();
     * return result;
     * } catch (Exception e){
     * Notification.show("No fue posible acceder a la información");
     * }
     * 
     * return result;
     * }
     */

    public List<Derivacion> obtenerDerivaciones(Situacion aSituacion) {
        return dr.findBySituacion(aSituacion);
    }

    public List<Derivacion> obtenerDerivacionesActivas(Situacion aSituacion) {
        return dr.findBySituacionAndFechaBajaIsNull(aSituacion);
    }

    public void actualizarDerivacion(Derivacion d) {
        dr.saveAndFlush(d);

    }
public void borrar(Derivacion item) {
        // rar.delete(item);
        item.setFechaBaja(LocalDateTime.now());

        if (dr.saveAndFlush(item) == null) {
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