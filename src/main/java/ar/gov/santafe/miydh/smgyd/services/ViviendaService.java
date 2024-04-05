package ar.gov.santafe.miydh.smgyd.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vaadin.flow.component.notification.Notification;

import ar.gov.santafe.miydh.smgyd.data.Vivienda;
import ar.gov.santafe.miydh.smgyd.data.ViviendaRepository;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Persona;

@Service
public class ViviendaService {

    @Autowired
    private ViviendaRepository vr;
    
    public boolean crearVivienda(Ficha aFicha, Persona personaFicha){
        Vivienda aGuardar= new Vivienda(aFicha,personaFicha);
        Vivienda guardada=vr.save(aGuardar);
        if(guardada.getViviendaId()>0){
            return true;
        }else {
            return false;
        }
        
    }

    public Vivienda obtenerPorFicha(Integer fichaId) {
        //es el id de la ficha no de la vivienda
        Optional<Vivienda> viviendaOpt= vr.findByFichaId(fichaId);
        Vivienda result=new Vivienda();
        try{
            result=viviendaOpt.get();
            return result;
        } catch (Exception e){
          Notification.show("No fue posible acceder a la información");
        }
        return result;
    }

    public void actualizarVivienda(Vivienda v) {
        vr.saveAndFlush(v);
    }
    
}