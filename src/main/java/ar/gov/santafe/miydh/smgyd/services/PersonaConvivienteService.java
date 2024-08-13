package ar.gov.santafe.miydh.smgyd.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Persona;
import ar.gov.santafe.miydh.smgyd.data.PersonaConviviente;
import ar.gov.santafe.miydh.smgyd.data.PersonaConvivienteRepository;

@Service
public class PersonaConvivienteService {
    @Autowired
    private PersonaConvivienteRepository pcr;
    @Autowired
    private FichaService fs;
    @Autowired
    private PersonaService ps;
    
    public boolean crearConviviente(int idFicha,String observaciones, String dni, String vinculo,String nombre, String apellido){
        Ficha ficha=fs.obtenerPorId(idFicha);
        Persona persona=ps.obtenerCrearPersona("0");

        /* 5/8/24
        //traer nombres y apellidos y actualizar la persona esa con esos datos.
        if(persona.getNombre() == null){
            persona.setNombre(nombre);
        } 
        if(persona.getApellido()==null){
            persona.setApellido(apellido);
        }
        ps.actualizarPersona(persona);
        */
        
        PersonaConviviente pConviviente=new PersonaConviviente(observaciones,ficha,persona,dni,nombre,apellido,vinculo);
        PersonaConviviente pConvivienteGuardada=pcr.save(pConviviente);
        if(pConvivienteGuardada.getPersonaConvivienteId()>0){
            return true;
        }else {
            return false;
        }
    }

    public List<PersonaConviviente> obtenerConvivientes(int idFicha){
        return pcr.obtenerConvivientesPorIdFicha(idFicha);
    }

    public void borrar(PersonaConviviente personaConviviente) {
        pcr.delete(personaConviviente);
    }

    public void actualizar(PersonaConviviente pc) {
        pcr.saveAndFlush(pc);
    }
}
