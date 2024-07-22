package ar.gov.santafe.miydh.smgyd.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.Situacion;
import ar.gov.santafe.miydh.smgyd.data.Derivacion;
import ar.gov.santafe.miydh.smgyd.data.DerivacionRepository;

@Service
public class DerivacionService {

    @Autowired
    private DerivacionRepository dr;

    public boolean crearDerivacion(LocalDate aFechaDerivacion, LocalDateTime aFechaAlta,
            String aMotivo, Equipo aEquipoIdOrigen, Equipo aEquipoIdDestino,
            String aInstitucionDestino,Situacion aSituacion) {
        Derivacion aGuardar = new Derivacion(aFechaDerivacion, aFechaAlta, aMotivo,
                aEquipoIdOrigen, aEquipoIdDestino, aInstitucionDestino,aSituacion);
        Derivacion guardada = dr.save(aGuardar);
        if (guardada.getDerivacionId() > 0) {
            return true;
        } else {
            return false;
        }

    }

    /*
     * public Beneficio obtenerPorFicha(Integer fichaId) { //esto es para
     * beneficioService.obtenerFicha(fichaId)- this.poblarComponente(beneficioView)
     * Optional<Beneficio> beneficioOpt = br.findByFichaId(fichaId);
     * Beneficio result=new Beneficio();
     * try{
     * result=beneficioOpt.get();
     * return result;
     * } catch (Exception e){
     * Notification.show("No fue posible acceder a la información");
     * }
     * 
     * return result;
     * }
     */

    public List<Derivacion> obtenerDerivaciones(Situacion aSituacion) {
        return dr.findBySituacion(aSituacion);
    }

    public void actualizarDerivacion(Derivacion d) {
        dr.saveAndFlush(d);

    }

}