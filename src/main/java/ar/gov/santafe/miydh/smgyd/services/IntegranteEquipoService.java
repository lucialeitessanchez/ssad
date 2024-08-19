package ar.gov.santafe.miydh.smgyd.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.notification.NotificationVariant;

import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.IntegranteEquipo;
import ar.gov.santafe.miydh.smgyd.data.IntegranteEquipoRepository;
import ar.gov.santafe.miydh.smgyd.data.User;

@Service
public class IntegranteEquipoService {

    @Autowired
    private IntegranteEquipoRepository IEr;

    public boolean crearIntegranteEquipo(IntegranteEquipo integranteEquipo) {
        IntegranteEquipo guardado = IEr.save(integranteEquipo);
        if (guardado.getIntegranteEquipoId() > 0) {

            Notification notification = new Notification("Se guardó correctamente el integrante", 3000,
                    Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS); // Cambiar el color a verde
            notification.open();
            return true;

        } else {
            Notification notification = new Notification("No se pudo guardar el integrante", 3000,
                    Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR); // Cambiar el color a verde
            notification.open();

            return false;
        }

    }

    public List<String> obtenerIntegrantes() {
        List<String> result = new ArrayList<String>();
        for (IntegranteEquipo ie : this.IEr.findAll()) {
            result.add(ie.getPersonaPersona().getNombre());
        }
        return result;
    }

    public List<IntegranteEquipo> traerTodos() {
        return IEr.findAll();
    }

    public List<IntegranteEquipo> traerPorEquipo(Equipo anEquipo) {
        return IEr.findByEquipoEquipoAndFechaBajaIsNull(anEquipo);
    }

    public void borrar(IntegranteEquipo item) {
        // rar.delete(item);
        item.setFechaBaja(LocalDateTime.now());

        if (IEr.saveAndFlush(item) == null) {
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

    public IntegranteEquipo obtenerPorUser(User loggedUser) {
        return IEr.findOneByUser(loggedUser).get(0);
    }

    public List<IntegranteEquipo> obtenerPorEquipo(Equipo equipoEquipo) {
        return IEr.findByEquipoEquipoAndFechaBajaIsNull(equipoEquipo);
    }

    public IntegranteEquipo obtenerPorId(Integer integranteId) {
        Optional<IntegranteEquipo> result = IEr.findById(Long.valueOf(integranteId));
        return result.get();
    }
}
