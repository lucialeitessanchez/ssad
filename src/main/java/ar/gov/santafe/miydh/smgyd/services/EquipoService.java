package ar.gov.santafe.miydh.smgyd.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.EquipoRepository;

@Service
public class EquipoService {

    @Autowired
    private EquipoRepository Er;

    public List<String> obtenerNombresEquipos(){
        List<String> result= new ArrayList<String>();
        for (Equipo e : this.Er.findAll()){
            result.add(e.getNombreEquipo());
        }
        return result;
    }

    public List<Equipo> traerTodos() {
        return Er.findAll();
    }

    
}
