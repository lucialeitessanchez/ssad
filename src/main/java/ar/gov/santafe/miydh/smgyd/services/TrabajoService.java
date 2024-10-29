package ar.gov.santafe.miydh.smgyd.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vaadin.flow.component.notification.Notification;

import ar.gov.santafe.miydh.smgyd.data.Trabajo;
import ar.gov.santafe.miydh.smgyd.data.TrabajoRepository;
import ar.gov.santafe.miydh.smgyd.data.Beneficio;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Persona;
import ar.gov.santafe.miydh.smgyd.data.RedAfectiva;

@Service
public class TrabajoService {

    @Autowired
    private TrabajoRepository tr;

    
    public boolean crearTrabajo(Ficha aFicha, Persona personaFicha){
        Trabajo aGuardar= new Trabajo(aFicha,personaFicha);
        Trabajo guardada=tr.save(aGuardar);
        if(guardada.getId()>0){
            return true;
        }else {
            return false;
        }
        
    }

  public Trabajo obtenerPorFicha(Integer fichaId) { //esto es para trabajoService.obtenerFicha(fichaId)- this.poblarComponente(trabajoView)
    Optional<Trabajo> trabajoOpt = tr.findByFichaId(fichaId);
    Trabajo result=new Trabajo();
        try{
            result=trabajoOpt.get();
            return result;
        } catch (Exception e){
        Notification.show("No fue posible acceder a la información");
        }

        return result;
}
    public void crearTrabajo(Trabajo trabajo) {
        tr.save(trabajo);
    }
    
    public void actualizarTrabajo(Trabajo v) {
            tr.saveAndFlush(v);
    }

     public List<Trabajo> obtenerTrabajos(int idFicha){
        return tr.findAllByFichaId(idFicha);
    }
        
    public void borrar(Trabajo item) {
        tr.delete(item);
    }    


    
}