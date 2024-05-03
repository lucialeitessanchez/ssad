package ar.gov.santafe.miydh.smgyd.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ar.gov.santafe.miydh.smgyd.data.Beneficio;
import ar.gov.santafe.miydh.smgyd.data.BeneficioRepository;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Persona;

@Service
public class BeneficioService {

    @Autowired
    private BeneficioRepository br;
    
    public boolean crearBeneficio(Ficha aFicha, Persona personaFicha){
        Beneficio aGuardar= new Beneficio(aFicha,personaFicha);
        Beneficio guardada=br.save(aGuardar);
        if(guardada.getBeneficioId()>0){
            return true;
        }else {
            return false;
        }
        
    }
    
}