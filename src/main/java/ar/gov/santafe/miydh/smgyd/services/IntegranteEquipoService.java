package ar.gov.santafe.miydh.smgyd.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.IntegranteEquipo;
import ar.gov.santafe.miydh.smgyd.data.IntegranteEquipoRepository;

@Service
public class IntegranteEquipoService {

    @Autowired
    private IntegranteEquipoRepository IEr;

    public List<String> obtenerIntegrantes(){
        List<String> result= new ArrayList<String>();
        for (IntegranteEquipo ie : this.IEr.findAll()){
            result.add(ie.getPersonaPersona().getNombre());
        }
        return result;
    }

    public List<IntegranteEquipo> traerTodos() {
        return IEr.findAll();
    }

    public List<IntegranteEquipo> traerPorEquipo(Equipo anEquipo){
        return IEr.findByEquipoEquipo(anEquipo);
    }

    
}
