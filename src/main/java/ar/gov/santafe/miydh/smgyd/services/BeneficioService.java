package ar.gov.santafe.miydh.smgyd.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vaadin.flow.component.notification.Notification;

import ar.gov.santafe.miydh.smgyd.data.Beneficio;
import ar.gov.santafe.miydh.smgyd.data.BeneficioRepository;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Persona;
import ar.gov.santafe.miydh.smgyd.data.PersonaConviviente;
import ar.gov.santafe.miydh.smgyd.data.Trabajo;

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

    public void crearBeneficio(Beneficio beneficio) {
        br.save(beneficio);
    }

    public Beneficio obtenerPorFicha(Integer fichaId) { //esto es para beneficioService.obtenerFicha(fichaId)- this.poblarComponente(beneficioView)
    Optional<Beneficio> beneficioOpt = br.findByFichaId(fichaId);
    Beneficio result=new Beneficio();
        try{
            result=beneficioOpt.get();
            return result;
        } catch (Exception e){
        Notification.show("No fue posible acceder a la información");
        }

        return result;
    }

    public List<Beneficio> obtenerBeneficios(int idFicha){
        return br.obtenerBeneficiosPorIdFicha(idFicha);
    }


    public void actualizarBeneficio(Beneficio b) {
        br.saveAndFlush(b);
        
    }
    
}