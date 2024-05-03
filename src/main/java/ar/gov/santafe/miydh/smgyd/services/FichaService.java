package ar.gov.santafe.miydh.smgyd.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.FichaRepository;
import ar.gov.santafe.miydh.smgyd.data.Persona;

@Service
public class FichaService {
    @Autowired
    private FichaRepository fr;
    @Autowired
    private EducacionService educacionS;
    @Autowired
    private BeneficioService beneficioS;
    @Autowired
    private PersonaService personaS;
    @Autowired
    private TrabajoService trabajoS;
    @Autowired
    private ViviendaService viviendaS;
    @Autowired
    private RedAfectivaService redAfectivaS;
    @Autowired
    private SaludService saludS;

    public List<Ficha> buscarPorDNI(String value) {
        List<Ficha> result=new ArrayList<Ficha>();
        List<Ficha> fichas=fr.findAll();
        for(Ficha f: fichas){
            if(f.getPersonaPersona().getNrodoc().contains(value)){
                result.add(f);
            }
        }
        return result;
    }

    public List<Ficha> buscarPorApellido(String value) {
        List<Ficha> result=new ArrayList<Ficha>();
        List<Ficha> fichas=fr.findAll();
        for(Ficha f: fichas){
            if(f.getPersonaPersona().getApellido().contains(value)){
                result.add(f);
            }
        }
        return result;
    }

    public List<Ficha> buscarPorId(int idFicha) {
        List<Ficha> result = new ArrayList<Ficha>();
        Optional<Ficha> optFicha=fr.findById(Long.valueOf(idFicha));
        if(optFicha.isPresent()){
            result.add(optFicha.get());
        }
        return result;
    }

    

    public void asociarFicha(Long idFicha){
        //se debería llamar al servicio de equipo para que haga esta lógica
        Boolean permitirEdicion=true;//cambiar por metodo que valide permisos
        
        
    }

    public Boolean crearFicha(String aDni) {
        Persona personaFicha=personaS.obtenerCrearPersonaParaFicha(aDni);

        Ficha fichaAGuardar= new Ficha();
        fichaAGuardar.setPersona(personaFicha);
        Ficha fichaGuardada=fr.save(fichaAGuardar);
        if(fichaGuardada.getFichaId()>0){
            educacionS.crearEducacion(fichaGuardada,personaFicha);
            beneficioS.crearBeneficio(fichaGuardada,personaFicha);
            saludS.crearSalud(fichaGuardada);
            trabajoS.crearTrabajo(fichaGuardada,personaFicha); //trabajo necesita persona
            viviendaS.crearVivienda(fichaGuardada,personaFicha); //vivienda necesita persona
            redAfectivaS.crearReadAfectiva(fichaGuardada,personaFicha);//red afectiva necesita persona

            return true;
        }else {
            return false;
        }

    }
    
    /*
    public List<Ficha> buscarPorDNI(String aDNI){
        return fr.findByDniContaining(aDNI);
    }
    public Boolean crearFicha(String dniTitular){
        //cuando se crea una nueva ficha, se deben crear todas las entidades asociadas con sus campos vaciós(trabajo, datos personales, etc)
        //pendiente hasta que existan las entidades
        Ficha nuevaFicha=new Ficha(LocalDate.now(), null, dniTitular);
        Ficha persistedFicha=fr.save(nuevaFicha);
        if(persistedFicha.getId()>0){
            return true;
        }else return false;
    }
    public List<Ficha> buscarPorId(Long anId) {
        List<Ficha> result=new ArrayList<Ficha>();
        Optional<Ficha> fichaBuscada=fr.findById(anId);
        if(fichaBuscada.isPresent()){
            result.add(fichaBuscada.get());
        }
        return result;
    }*/
}
