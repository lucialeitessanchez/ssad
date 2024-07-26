package ar.gov.santafe.miydh.smgyd.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.notification.NotificationVariant;

import ar.gov.santafe.miydh.smgyd.data.Beneficio;
import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.EquipoRepository;
import ar.gov.santafe.miydh.smgyd.data.IntegranteEquipo;
import ar.gov.santafe.miydh.smgyd.data.Localidad;
//import ar.gov.santafe.miydh.smgyd.data.RedAfectiva;
import ar.gov.santafe.miydh.smgyd.data.Situacion;

@Service
public class EquipoService {

    @Autowired
    private EquipoRepository Er;

    public Optional<Equipo> obtenerPorIdEquipo(long id) {
        Optional<Equipo> result = Er.findById(id);
        return result;
    }

     public void crearEquipo(Equipo equipo) {
        Er.save(equipo);
    }

    public boolean crearEquipo(String nombreEquipo, String mailEquipo, Localidad equipoLocalidadComboBox) {
        // Ficha aFicha = fs.obtenerPorId(ficha_id);
        Equipo aGuardar = new Equipo(nombreEquipo, mailEquipo, equipoLocalidadComboBox);

        Equipo guardado = Er.save(aGuardar);
        if (guardado.getEquipoId() > 0) {

            Notification notification = new Notification("Se guardó el Equipo correctamente", 3000,
                    Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS); // Cambiar el color a verde
            notification.open();
            return true;

        } else {

            Notification notification = new Notification("No se pudo guardar el Equipo - Verifique", 3000,
                    Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR); // Cambiar el color a verde
            notification.open();
            return false;
        }

    }

    public List<String> obtenerNombresEquipos() {
        List<String> result = new ArrayList<String>();
        for (Equipo e : this.Er.findAll()) {
            result.add(e.getNombreEquipo());
        }
        return result;
    }

    public List<Equipo> traerTodos() {
        return Er.findAll();
    }

    public void actualizarEQ(Equipo EQ) {
        Er.saveAndFlush(EQ);
    }

    public Boolean tieneSituacion(Situacion aSituacion,Equipo anEquipo){
        return aSituacion.getEquipo().getEquipoId().intValue()==anEquipo.getEquipoId().intValue();
    }

    public void borrar(Equipo item) {
        // rar.delete(item);
        item.setFechaBaja(LocalDateTime.now());
        if (Er.saveAndFlush(item) == null) {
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
