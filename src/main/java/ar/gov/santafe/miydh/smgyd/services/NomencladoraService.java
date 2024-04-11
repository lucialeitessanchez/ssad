package ar.gov.santafe.miydh.smgyd.services;

import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.data.NomencladoraRepository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vaadin.flow.component.notification.Notification;

@Service
public class NomencladoraService {

    @Autowired
    private NomencladoraRepository nr;

    public List<Nomencladora> obtenerPorTipo(String tipoNomencladora){
        return this.nr.findAllByTipoNomenclador(tipoNomencladora);
    }

    public List<String> obtenerDescripcionesPorTipo(String tipoNomencladora){
        List<Nomencladora> nomencladoras=this.nr.findAllByTipoNomenclador(tipoNomencladora);
        List<String> result =new ArrayList<String>();
        for (Nomencladora n : nomencladoras){
            result.add(n.getDescripcion());
        }
        return result;
    }
    
    public boolean crearNomenclacion(String tipoNomencladora, String aDescripcion){
        Nomencladora newNomencladora=new Nomencladora(tipoNomencladora, aDescripcion);
        Nomencladora savedNomencladora=nr.save(newNomencladora);
        if(savedNomencladora.getNomencladoraId()>0){
            return true;
        }else return false;
    }

    public Nomencladora obtenerPorTipoYDescripcion(String tipo, String desc) {
        List<Nomencladora> tiposTrabajo= this.obtenerPorTipo(tipo);
        Nomencladora result=tiposTrabajo.get(0);
        int i=0;
        Boolean encontrado=false;
        while(i<tiposTrabajo.size()&&!encontrado){
            if(tiposTrabajo.get(i).equals(desc)){
                result=tiposTrabajo.get(i);
                encontrado=true;
            }
            i++;
        }
        try{
            if(result.getDescripcion().isEmpty()){
                
            }
        }catch (Exception e){
            Notification.show("Error interno, no fue posible encontrar la nomencladora asociada");
        }
        return result;
    }
    
    public boolean actualizarDescripcionNomencladora(String tipoNomencladora, String descripcionNomencladora, String nuevaDescripcion) {
        // Obtener la nomencladora a actualizar
        Nomencladora nomencladora = nr.findByTipoNomencladorAndDescripcion(tipoNomencladora, descripcionNomencladora);
        
        if (nomencladora != null) {
            // Actualizar la descripción
            nomencladora.setDescripcion(nuevaDescripcion);
            
            // Guardar la nomencladora actualizada
            Nomencladora updatedNomencladora = nr.save(nomencladora);
            
            // Verificar si la actualización fue exitosa
            return updatedNomencladora != null;
        } else {
            // La nomencladora no fue encontrada
            return false;
        }
    }
}
