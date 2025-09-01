package ar.gov.santafe.miydh.smgyd.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ar.gov.santafe.miydh.smgyd.data.Derivacion;
import ar.gov.santafe.miydh.smgyd.data.DerivacionRepository;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Persona;
import ar.gov.santafe.miydh.smgyd.data.PersonaRepository;
import ar.gov.santafe.miydh.smgyd.data.Situacion;
import ar.gov.santafe.miydh.smgyd.data.SituacionRepository;
import ar.gov.santafe.miydh.smgyd.data.FichaRepository;
import ar.gov.santafe.miydh.smgyd.data.Intervencion;
import ar.gov.santafe.miydh.smgyd.data.IntervencionRepository;


@Service
public class PersonaService {

    @Autowired
    private PersonaRepository pr;
    @Autowired
    private FichaRepository fr;
    @Autowired
    private SituacionRepository situacionRepository;
    @Autowired
    private DerivacionRepository derivacionRepository;
    @Autowired
    private IntervencionRepository intervencionRepository;

    public Persona obtenerCrearPersona(String aDNI) {
        if (pr.findByNrodoc(aDNI).isEmpty()) {
            this.crearPersona(aDNI);
        }
        // verificar tiempos...
        Persona fountPersona = pr.findByNrodoc(aDNI).get(0);
        return fountPersona;
    }

    public boolean crearPersona(String aDNI) {
        Persona aGuardar = new Persona(aDNI);
        Persona guardada = pr.save(aGuardar);
        if (guardada.getId() > 0) {
            return true;
        } else {
            return false;
        }

    }

    public List<Persona> buscarPorDNI(String value) {
        return pr.findByNrodocContaining(value);
    }

    public void actualizarPersona(Persona aPersona) {
        pr.saveAndFlush(aPersona);
        // Si tiene fecha de fallecimiento, dar de baja en cascada
    if (aPersona.getFFallec() != null) {
        Ficha ficha = fr.findByPersona(aPersona);
        if (ficha != null) {
            darDeBajaFicha(ficha);
        }
    }
    }
private void darDeBajaFicha(Ficha ficha) {
    // Dar de baja situaciones asociadas
    List<Situacion> situaciones = situacionRepository.findAllByFichaId(ficha.getFichaId());
    
    for (Situacion s : situaciones) {
        // Dar de baja derivaciones de cada situación
        List<Derivacion> derivaciones = derivacionRepository.findBySituacion(s);
        derivaciones.forEach(d -> d.setFechaBaja(LocalDateTime.now()));
        derivacionRepository.saveAll(derivaciones);

        // Dar de baja intervenciones de cada situación
        List<Intervencion> intervenciones = intervencionRepository.findBySituacion(s); // si está mapeado como @OneToMany
      //  List<Intervencion> findBySituacionAndFechaBajaIsNull(Situacion s);
        if (intervenciones != null) {
            intervenciones.forEach(i -> i.setFechaBaja(LocalDateTime.now()));
            intervencionRepository.saveAll(intervenciones);
        }

        // Dar de baja la situación
        s.setFechaBaja(LocalDate.now());
    }

    situacionRepository.saveAll(situaciones);

    // Finalmente dar de baja la ficha
    ficha.setFechaBaja(LocalDate.now());
    fr.save(ficha);
}

    public Persona obtenerPorId(Long personaId) {
        Optional<Persona> result = pr.findById(Long.valueOf(personaId));
        return result.get();
    }
}