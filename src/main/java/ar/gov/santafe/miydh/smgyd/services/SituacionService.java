package ar.gov.santafe.miydh.smgyd.services;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Situacion;
import ar.gov.santafe.miydh.smgyd.data.SituacionRepository;



@Service
public class SituacionService {

    @Autowired
    private SituacionRepository sr;
    
    public boolean crearSituacion(Ficha aFicha,LocalDate aFechaContacto, String aReferencia, String aDescripcionSituacion, String aObservaciones ){
        Situacion aGuardar= new Situacion(aFicha,aReferencia,aFechaContacto,aDescripcionSituacion,aObservaciones);
        Situacion guardada=sr.save(aGuardar);
        if(guardada.getSituacionId()>0){
            return true;
        }else {
            return false;
        }
        
    }

    /*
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
    */

    public List<Situacion> obtenerSituacions(int idFicha){
        return sr.findAllByFichaId(idFicha);
    }


    public void actualizarSituacion(Situacion s) {
        sr.saveAndFlush(s);
        
    }
    
}