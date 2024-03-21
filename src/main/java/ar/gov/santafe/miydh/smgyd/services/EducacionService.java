package ar.gov.santafe.miydh.smgyd.services;

import ar.gov.santafe.miydh.smgyd.data.Educacion;
import ar.gov.santafe.miydh.smgyd.data.EducacionRepository;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Persona;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EducacionService {

    @Autowired
    private EducacionRepository er;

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
    
}
