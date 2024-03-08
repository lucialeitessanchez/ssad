package ar.gov.santafe.miydh.smgyd.services;

import ar.gov.santafe.miydh.smgyd.data.Educacion;
import ar.gov.santafe.miydh.smgyd.data.EducacionRepository;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EducacionService {

    @Autowired
    private EducacionRepository er;
    private NomencladoraService ns;

    public Optional<Educacion> obtenerPorIdEducacion(long id){
        Optional<Educacion> result =er.findById(id);
        return result;
    }
    /*
    public boolean crearEducacion(Boolean cursaActualmente,String observaciones, String descripcionEducativa){
        //LLAMADA A NOMENCLADORA SERVICE obtener por tipo y descripción tipo=nivel_educativo descripcion=descripcionEducativa
        Nomencladora tipoEducacion=new Nomencladora();//esto no va.. es para que funcione ahora
        Educacion newEducacion=new Educacion(cursaActualmente,observaciones,tipoEducacion);
        Educacion savedEducacion=er.save(newEducacion);
        if(savedEducacion.getId()>0){
            return true;
        }else return false;
    }
    */
}
