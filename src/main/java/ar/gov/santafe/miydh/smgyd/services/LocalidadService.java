package ar.gov.santafe.miydh.smgyd.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ar.gov.santafe.miydh.smgyd.data.Localidad;
import ar.gov.santafe.miydh.smgyd.data.LocalidadRepository;

@Service
public class LocalidadService {

    @Autowired
    private LocalidadRepository lr;

    public List<String> obtenerNombresLocalidades(){
        List<String> result= new ArrayList<String>();
        for (Localidad e : this.lr.findAll()){
            result.add(e.getLocalidad());
        }
        return result;
    }

    public List<Localidad> traerTodas() {
        return lr.findAll();
    }

    
}
