package ar.gov.santafe.miydh.smgyd.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Persona;
import ar.gov.santafe.miydh.smgyd.data.RedAfectiva;
import ar.gov.santafe.miydh.smgyd.data.RedAfectivaRepository;

@Service
public class RedAfectivaService {

    @Autowired
    private RedAfectivaRepository rar;
    
    public boolean crearReadAfectiva(Ficha aFicha, Persona personaFicha){
        RedAfectiva aGuardar= new RedAfectiva(aFicha,personaFicha);
        RedAfectiva guardada=rar.save(aGuardar);
        if(guardada.getRedAfectivaId()>0){
            return true;
        }else {
            return false;
        }
        
    }

}
