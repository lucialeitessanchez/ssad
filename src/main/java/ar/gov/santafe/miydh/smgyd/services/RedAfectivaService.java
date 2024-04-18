package ar.gov.santafe.miydh.smgyd.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.RedAfectiva;
import ar.gov.santafe.miydh.smgyd.data.RedAfectivaRepository;

@Service
public class RedAfectivaService {

    @Autowired
    private RedAfectivaRepository rar;
    @Autowired 
    private FichaService fs;
    
    public boolean crearReadAfectiva(int ficha_id,String tipo_red, String relacion, String nombres, String datosContacto, String observaciones ){
        Ficha aFicha=fs.obtenerPorId(ficha_id);
        RedAfectiva aGuardar= new RedAfectiva(aFicha,tipo_red,relacion, nombres, datosContacto, observaciones);
        
        RedAfectiva guardada=rar.save(aGuardar);
        if(guardada.getRedAfectivaId()>0){
            return true;
        }else {
            return false;
        }
        
    }

    public List<RedAfectiva> obtenerPorIdFicha(int id_ficha) {
        return rar.obtenerRAPorIdFicha(id_ficha);
    }

    public void actualizarRA(RedAfectiva aRA) {
        rar.saveAndFlush(aRA);
    }

    public void borrar(RedAfectiva item) {
        rar.delete(item);
    }

}
