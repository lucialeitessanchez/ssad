package ar.gov.santafe.miydh.smgyd.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vaadin.flow.component.notification.Notification;

import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjunto;
import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjuntoDTO;
import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjuntoRepository;

@Service
public class ArchivoAdjuntoService {
    @Autowired
    private ArchivoAdjuntoRepository aar;

    public boolean crearArchivo(Long id_owner, String fileName, String origen, byte[] somedata,String aDate, String aSize, String aMimeType){
        ArchivoAdjunto aGuardar=new ArchivoAdjunto();
        aGuardar.setId_owner(id_owner);
        aGuardar.setNombreArchivo(fileName);
        aGuardar.setData(somedata);
        aGuardar.setFechaHoraSubida(aDate);
        aGuardar.setTamanioArchivo(aSize);
        aGuardar.setOrigen(origen);
        aGuardar.setMimeType(aMimeType);
        ArchivoAdjunto guardada=aar.save(aGuardar);
        if(guardada.getId()>0L){
            return true;
        }else {
            return false;
        }
    }

    public Boolean borrarArchivo(Long idArchivo){
        try{
            aar.deleteById(idArchivo);
        } catch (Exception e){
            return false;
        }
        return true;
    }

    public ArchivoAdjunto obtenerArchivoPorId(Long idArchivo){
        Optional<ArchivoAdjunto> optionalArchivo=aar.findById(idArchivo);
        ArchivoAdjunto result = new ArchivoAdjunto();
        try{
            result=optionalArchivo.get();
            return result;
        } catch (Exception e){
        Notification.show("No fue posible acceder a la información");
        }

        return result;
    }

    public List<String> obtenerNombresArchivos(Long anIdOwner,String origen){
        return aar.findNombresByOwnerIdAndOrigen(anIdOwner,origen);
    }

    public ArchivoAdjunto obtenerArchivoByNombreAndOwner(String item, Long id) {
        return aar.findByNombreAndOwner(item,id);
    }

    public List<ArchivoAdjuntoDTO> obtenerPorArchivoOwnerYOrigen(Long id,String origen) {
        return aar.findByIdOwnerAndOrigenWithoutData(id,origen);
    }

    public boolean tieneAdjuntos(Long ownerId, String origen) {
        List<ArchivoAdjuntoDTO> adjuntos = obtenerPorArchivoOwnerYOrigen(ownerId, origen);
        return adjuntos != null && !adjuntos.isEmpty();
    }
}
