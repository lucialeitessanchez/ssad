package ar.gov.santafe.miydh.smgyd.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Persona;
import ar.gov.santafe.miydh.smgyd.data.PersonaRepository;

@Service
public class PersonaService {

    @Autowired
    private PersonaRepository pr;
    public Persona obtenerCrearPersonaParaFicha(String aDNI){
        if(pr.findByNrodoc(aDNI).isEmpty()){
            this.crearPersona(aDNI);
        } 
        //verificar tiempos...
        Persona fountPersona = pr.findByNrodoc(aDNI).get(0);
        return fountPersona;
    }
    public boolean crearPersona(String aDNI){
        Persona aGuardar= new Persona(aDNI);
        Persona guardada=pr.save(aGuardar);
        if(guardada.getPersonaId()>0){
            return true;
        }else {
            return false;
        }
        
    }
    public List<Persona> buscarPorDNI(String value) {
        return pr.findByNrodocContaining(value);
    }
    public void actualizarPersona(Persona aPersona) {
        pr.saveAndFlush(aPersona);
    }
    
}