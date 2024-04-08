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
        Trabajo aGuardar= new Trabajo(aFicha,personaFicha);
        Trabajo guardada=tr.save(aGuardar);
        if(guardada.getTrabajoId()>0){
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

        public void actualizarTrabajo(Trabajo v) {
            tr.saveAndFlush(v);
        }
        
        


    
}