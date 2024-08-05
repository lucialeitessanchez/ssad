package ar.gov.santafe.miydh.smgyd.services;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.IntegranteEquipo;
import ar.gov.santafe.miydh.smgyd.data.Intervencion;
import ar.gov.santafe.miydh.smgyd.data.IntervencionRepository;
import ar.gov.santafe.miydh.smgyd.data.Situacion;

@Service
public class IntervencionService {
    @Autowired
    private IntervencionRepository ir;

    public boolean crearIntervencion(LocalDate fechaIntervencion,Situacion situacionView, String accionesAseguir, String observaciones, Equipo equipoUsr, IntegranteEquipo integranteEquipoUsr,String tipo) {
        Intervencion aGuardar= new Intervencion(fechaIntervencion,situacionView,accionesAseguir,observaciones,equipoUsr,integranteEquipoUsr,tipo);
        Intervencion guardada=ir.save(aGuardar);
        if(guardada.getIntervencionId()>0){
            return true;
        }else {
            return false;
        }
    }

    public List<Intervencion> obtenerPorSituacion(Situacion Sit){
        return this.ir.findBySituacion(Sit);
    }
}
