package ar.gov.santafe.miydh.smgyd.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ar.gov.santafe.miydh.smgyd.data.Vivienda;
import ar.gov.santafe.miydh.smgyd.data.ViviendaRepository;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Persona;

@Service
public class ViviendaService {

    @Autowired
    private ViviendaRepository tr;
    
    public boolean crearVivienda(Ficha aFicha, Persona personaFicha){
        Vivienda aGuardar= new Vivienda(aFicha,personaFicha);
        Vivienda guardada=tr.save(aGuardar);
        if(guardada.getViviendaId()>0){
            return true;
        }else {
            return false;
        }
        
    }
    
}