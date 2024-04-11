package ar.gov.santafe.miydh.smgyd.services;

import ar.gov.santafe.miydh.smgyd.data.Salud;
import ar.gov.santafe.miydh.smgyd.data.SaludRepository;
import ar.gov.santafe.miydh.smgyd.data.Trabajo;
import ar.gov.santafe.miydh.smgyd.data.Ficha;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vaadin.flow.component.notification.Notification;

@Service
public class SaludService {

    @Autowired
    private SaludRepository sr;
    @Autowired
    private NomencladoraService ns;

    public Optional<Salud> obtenerPorIdSalud(long id){
        Optional<Salud> result =sr.findById(id);
        return result;
    }
    
    public boolean crearSalud(Ficha aFicha){
        Salud aGuardar= new Salud(aFicha);
        Salud guardada=sr.save(aGuardar);
        if(guardada.getSaludId()>0){
            return true;
        }else {
            return false;
        }
        
    }

    public Salud obtenerPorFicha(Integer fichaId) { //esto es para trabajoService.obtenerFicha(fichaId)- this.poblarComponente(trabajoView)
    Optional<Salud> saludOpt = sr.findByFichaId(fichaId);
    Salud result=new Salud();
        try{
            result=saludOpt.get();
            return result;
        } catch (Exception e){
        Notification.show("No fue posible acceder a la información");
        }

        return result;
    }
    
    public void actualizarSalud(Salud v) {
        sr.saveAndFlush(v);
    }
}
