package ar.gov.santafe.miydh.smgyd.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vaadin.flow.component.notification.Notification;

import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.FichaRepository;
import ar.gov.santafe.miydh.smgyd.data.IntegranteEquipo;
import ar.gov.santafe.miydh.smgyd.data.Persona;
import ar.gov.santafe.miydh.smgyd.data.Situacion;

@Service
public class FichaService {
    @Autowired
    private FichaRepository fr;
    @Autowired
    private EducacionService educacionS;
    @Autowired
    private PersonaService personaS;
    @Autowired
    private TrabajoService trabajoS;
    @Autowired
    private ViviendaService viviendaS;
    @Autowired
    private SaludService saludS;
    @Autowired
    private IntegranteEquipoService integranteEquipoS;

    public List<Ficha> buscarPorDNI(String value) {
        List<Ficha> result = fr.findByNroDocContaining(value);
        return result;
    }

    public List<Ficha>buscarPorDNIandEquipo(String nroDocValue, Equipo equipo){
          List<Ficha> result = fr.findByNroDocContainingAndEquipoEquipo(nroDocValue, equipo);
        return result;
    }
   
    public List<Ficha> buscarPorApellido(String value) {
        List<Ficha> result = fr.findByApellidoContaining(value);
        return result;
    }
    public List<Ficha> buscarPorApellidoAndEquipo(String value, Equipo equipo) {
        List<Ficha> result = fr.findByApellidoContainingAndEquipoEquipo(value, equipo);
        return result;
    }

    public List<Ficha> buscarPorId(int idFicha) {
        List<Ficha> result = new ArrayList<Ficha>();
        Optional<Ficha> optFicha = fr.findById(Long.valueOf(idFicha));
        if (optFicha.isPresent()) {
            result.add(optFicha.get());
        }
        return result;
    }
    

    public Boolean crearFicha(String aDni,IntegranteEquipo integrante) {
        if (!buscarPorDNI(aDni).isEmpty()) {
            return false;
        }
        Persona personaFicha = personaS.obtenerCrearPersona(aDni);

        Ficha fichaAGuardar = new Ficha();
        fichaAGuardar.setPersona(personaFicha);
        fichaAGuardar.setEquipoEquipo(integrante.getEquipoEquipo());
        fichaAGuardar.setIntegranteEquipoIntegranteEquipo(integrante);
        Ficha fichaGuardada = fr.save(fichaAGuardar);
        if (fichaGuardada.getFichaId() > 0) {
            educacionS.crearEducacion(fichaGuardada, personaFicha);
            saludS.crearSalud(fichaGuardada);
          //  trabajoS.crearTrabajo(fichaGuardada, personaFicha); // trabajo necesita persona
            viviendaS.crearVivienda(fichaGuardada, personaFicha); // vivienda necesita persona

            return true;
        } else {
            return false;
        }

    }

    public Ficha obtenerPorId(Integer fichaId) {
        Optional<Ficha> result = fr.findById(Long.valueOf(fichaId));
        return result.get();
    }

    /*public Ficha obtenerPorIdAndEquipo(Long fichaId,Equipo equipoEquipo) {
        List<Ficha> result = fr.findByIdAndEquipoEquipo(Long.valueOf(fichaId),equipoEquipo);
        return (Ficha) result;
    }*/
      public List<Ficha> obtenerAllFichas(){
        
        return fr.findAll();
    }

    public List<Ficha> buscarPorIdFichaYEquipo(int idFicha, Equipo equipoEquipo) {
        return fr.findByFichaIdAndEquipoEquipo(idFicha, equipoEquipo);
    }
   
}
