package ar.gov.santafe.miydh.smgyd.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ar.gov.santafe.miydh.smgyd.data.Trabajo;
import ar.gov.santafe.miydh.smgyd.data.TrabajoRepository;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.data.Persona;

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
    
}