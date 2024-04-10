package ar.gov.santafe.miydh.smgyd.services;

import ar.gov.santafe.miydh.smgyd.data.Educacion;
import ar.gov.santafe.miydh.smgyd.data.EducacionRepository;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Persona;
import ar.gov.santafe.miydh.smgyd.data.Trabajo;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vaadin.flow.component.notification.Notification;

@Service
public class EducacionService {

    @Autowired
    private EducacionRepository er;
    @Autowired
    private NomencladoraService ns;

    public Optional<Educacion> obtenerPorIdEducacion(long id){
        Optional<Educacion> result =er.findById(id);
        return result;
    }
    
    public boolean crearEducacion(Ficha aFicha,Persona aPersona){
        Educacion aGuardar= new Educacion(aFicha,aPersona);
        Educacion guardada=er.save(aGuardar);
        if(guardada.getEducacionId()>0){
            return true;
        }else {
            return false;
        }
        
    }
    public Educacion obtenerPorFicha(Integer fichaId) { //esto es para trabajoService.obtenerFicha(fichaId)- this.poblarComponente(trabajoView)
    Optional<Educacion> educacionOpt = er.findByFichaId(fichaId);
    Educacion result = new Educacion();
    
        try{
            result=educacionOpt.get();
            return result;
        } catch (Exception e){
        Notification.show("No fue posible acceder a la información");
        }

        return result;
    }

    public void actualizarEducacion(Educacion v) {
        er.saveAndFlush(v);
    }
}
