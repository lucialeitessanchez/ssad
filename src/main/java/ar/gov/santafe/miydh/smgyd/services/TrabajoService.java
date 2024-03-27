package ar.gov.santafe.miydh.smgyd.services;

import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vaadin.flow.component.notification.Notification;

import ar.gov.santafe.miydh.smgyd.data.Trabajo;
import ar.gov.santafe.miydh.smgyd.data.TrabajoRepository;
import ar.gov.santafe.miydh.smgyd.data.Vivienda;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.data.Persona;
import java.util.List;

@Service
public class TrabajoService {

    @Autowired
    private TrabajoRepository tr;
    @Autowired
    private NomencladoraService ns;
    
    public boolean crearTrabajo(Ficha aFicha, Persona personaFicha){
        Nomencladora sin_empleo=ns.obtenerPorTipoYDescripcion("TIPO_TRABAJO","SIN EMPLEO");
        Trabajo aGuardar= new Trabajo(aFicha,personaFicha,sin_empleo);
        Trabajo guardada=tr.save(aGuardar);
        if(guardada.getTrabajoId()>0){
            return true;
        }else {
            return false;
        }
        
    }

  public Trabajo obtenerPorFicha(Integer fichaId) { //esto es para trabajoService.obtenerFicha(fichaId)- this.poblarComponente(trabajoView)
    Optional<Trabajo> trabajoOpt = tr.findById(Long.valueOf(fichaId));
    try {
        return trabajoOpt.orElseThrow(() -> new NoSuchElementException("No se encontró ningún trabajo con el ID proporcionado"));
    } catch (NoSuchElementException e) {
        // Manejar la excepción adecuadamente, por ejemplo, registrándola o devolviendo un valor predeterminado
        Notification.show("No fue posible acceder a la información");
        e.printStackTrace(); // Opcionalmente, imprime el seguimiento de la pila
        return null; // Devuelve un valor predeterminado o maneja la situación de otra manera
    }
}


        public boolean actualizarTrabajo(Integer fichaId, String tipoTrabajo, Boolean trabajoFormal, String cupoLaboral,
        Boolean pensionNoContributiva, Boolean sabeEempa, String observacionEempa,
        String observaciones) {
        // Buscar el trabajo asociado a la ficha por su ID
        Optional<Trabajo> trabajos = tr.findByFichaId(fichaId);
        if (!trabajos.isEmpty()) {
        // Supongamos que solo hay un trabajo asociado a la ficha (puedes ajustar esto según tus necesidades)
        Trabajo trabajo = trabajos.get();

        // Actualizar los campos del trabajo
        /* 
        trabajo.setTipoTrabajo(tipoTrabajo);
        trabajo.setTrabajoFormal(trabajoFormal);
        trabajo.setCupoLaboral(cupoLaboral);
        trabajo.setPensionNoContributiva(pensionNoContributiva);
        trabajo.setSabeEempa(sabeEempa);
        trabajo.setObservacionEempa(observacionEempa);
        trabajo.setObservaciones(observaciones); 
        */

        // Guardar los cambios en la base de datos
        tr.save(trabajo);

        return true; // La actualización fue exitosa
        } else {
        return false; // No se encontró ningún trabajo asociado al ID de la ficha
        }
        }


    
}