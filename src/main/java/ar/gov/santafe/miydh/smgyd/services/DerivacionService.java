package ar.gov.santafe.miydh.smgyd.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Institucion;
import ar.gov.santafe.miydh.smgyd.data.IntegranteEquipo;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.data.Intervencion;
//import ar.gov.santafe.miydh.smgyd.data.IntervencionRepository;
import ar.gov.santafe.miydh.smgyd.data.Derivacion;
import ar.gov.santafe.miydh.smgyd.data.DerivacionRepository;

@Service
public class DerivacionService {

    @Autowired
    private DerivacionRepository dr;

    public boolean crearDerivacion(Intervencion aIntervencion, LocalDate aFechaDerivacion, LocalDateTime aFechaAlta,
            String aMotivo,
            String aObservaciones, Equipo aEquipoIdOrigen, Equipo aEquipoIdDestino,
            Institucion aInstitucionIdDestino) {
        Derivacion aGuardar = new Derivacion(aIntervencion, aFechaDerivacion, aFechaAlta, aMotivo, aObservaciones,
                aEquipoIdOrigen, aEquipoIdDestino, aInstitucionIdDestino);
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

    public List<Derivacion> obtenerDerivaciones(int intervencionId) {
        return dr.findAllByIntervencionId(intervencionId);
    }

    public void actualizarDerivacion(Derivacion d) {
        dr.saveAndFlush(d);

    }

}