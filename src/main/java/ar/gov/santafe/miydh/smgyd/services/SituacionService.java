package ar.gov.santafe.miydh.smgyd.services;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vaadin.flow.component.notification.Notification;

import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjuntoDTO;
import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.IntegranteEquipo;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.data.Situacion;
import ar.gov.santafe.miydh.smgyd.data.Localidad;
import ar.gov.santafe.miydh.smgyd.data.SituacionRepository;
import ar.gov.santafe.miydh.smgyd.dto.BusquedaSituacionesDTO;

@Service
public class SituacionService {

    @Autowired
    private SituacionRepository sr;

    public boolean crearSituacion(Ficha aFicha, LocalDate aFechaContacto, String aReferencia,
            String aDescripcionSituacion, String aObservaciones, Equipo aEquipo, IntegranteEquipo aIntegranteEquipo,
            Nomencladora aTipoContactoNomencladora, Nomencladora aMotivoContactoNomencladora) {
        Situacion aGuardar = new Situacion(aFicha, aReferencia, aFechaContacto, aDescripcionSituacion, aObservaciones,
                aEquipo, aIntegranteEquipo, aTipoContactoNomencladora, aMotivoContactoNomencladora);
        Situacion guardada = sr.save(aGuardar);
        if (guardada.getSituacionId() > 0) {
            return true;
        } else {
            return false;
        }

    }

    public List<Situacion> obtenerSituacions(int idFicha) {
        return sr.findAllByFichaId(idFicha);
    }

    public void actualizarSituacion(Situacion s) {
        sr.saveAndFlush(s);

    }

    public List<Situacion> obtenerAllSituaciones() {
        return sr.findAll();
    }

    public List<Situacion> obtenerPorParametros(BusquedaSituacionesDTO busquedaSituacionesDTO) {
                 
          return sr.findByParametros(
          busquedaSituacionesDTO.getFicha().intValue(),
          busquedaSituacionesDTO.getEquipo().intValue(),
          busquedaSituacionesDTO.getNrodoc(),
          busquedaSituacionesDTO.getMotivoContactoNomencladora().intValue(),
          busquedaSituacionesDTO.getFechaDesde(),
          busquedaSituacionesDTO.getFechaHasta(),
          busquedaSituacionesDTO.getLocalidad().intValue());
        
    }

    /*
     * public List<Situacion> obtenerPorParametros(BusquedaSituacionesDTO
     * busquedaSituacionesDTO) {
     * // Llama al método del repositorio con los parámetros necesarios
     * return sr.findByParametros(
     * busquedaSituacionesDTO.getFicha().intValue(),
     * busquedaSituacionesDTO.getEquipo().intValue(),
     * busquedaSituacionesDTO.getNrodoc(),
     * busquedaSituacionesDTO.getMotivoContactoNomencladora().intValue(),
     * busquedaSituacionesDTO.getFechaDesde(),
     * busquedaSituacionesDTO.getFechaHasta(),
     * busquedaSituacionesDTO.getLocalidad().intValue()
     * );
     * }
     */
    /*
     * public List<Situacion> obtenerPorParametros(BusquedaSituacionesDTO
     * busquedaSituacionesDTO) {
     * String Param = " 1 ";
     * 
     * if (busquedaSituacionesDTO.getFicha() != null) {
     * Param += " and s.ficha_id = " + busquedaSituacionesDTO.getFicha();
     * }
     * if (busquedaSituacionesDTO.getEquipo() != null) {
     * Param += " and s.equipo_id = " + busquedaSituacionesDTO.getEquipo();
     * }
     * if (busquedaSituacionesDTO.getNrodoc() != "") {
     * Param += " and p.nrodoc = " + busquedaSituacionesDTO.getNrodoc();
     * }
     * if (busquedaSituacionesDTO.getMotivoContactoNomencladora() != null) {
     * Param += " and s.motivo_contacto_nomencladora = " +
     * busquedaSituacionesDTO.getMotivoContactoNomencladora();
     * }
     * if (busquedaSituacionesDTO.getFechaDesde() != null &&
     * busquedaSituacionesDTO.getFechaHasta() != null) {
     * 
     * Param += " and s.fecha_contacto between " +
     * busquedaSituacionesDTO.getFechaDesde() + " and "
     * + busquedaSituacionesDTO.getFechaHasta();
     * }
     * if (busquedaSituacionesDTO.getLocalidad()!=null){
     * Param += " and p.localidad_real_id= "+busquedaSituacionesDTO.getLocalidad();
     * }
     * 
     * Notification.show(" " + Param);
     * // List<Situacion> result = new ArrayList<Situacion>();
     * //List<Situacion>findByParametros(String Param);
     * List<Situacion> situacionFiltrado = sr.findByParametros(Param);
     * return situacionFiltrado;
     * 
     * }
     */
    // int PfichaId =
    // busquedaSituacionesDTO.getFichaId()==0?0:busquedaSituacionesDTO.getFichaId();
    // int PmotivoId =
    // busquedaSituacionesDTO.getMotivoContactoNomencladora()==0?0:busquedaSituacionesDTO.getMotivoContactoNomencladora();
    /*
     * LocalDate PfechaDesde =
     * fechaDesde.getValue()==null?null:fechaDesde.getValue();
     * LocalDate PfechaHasta =
     * fechaHasta.getValue()==null?null:fechaHasta.getValue();
     * int PlocId =
     * comboLocalidad.getValue()==null?0:comboLocalidad.getValue().getLocalidadId();
     * int PequipoId =
     * comboEquipo.getValue()==null?0:comboEquipo.getValue().getEquipoId();
     * String Pnrodoc = nrodoc.getValue()==""?"":nrodoc.getValue();
     * 
     * 
     * String Param="";
     * if (busquedaSituacionesDTO.getFichaId()!=null){
     * Param+=" s.fichaId = :"+busquedaSituacionesDTO.getFichaId() + " and ";
     * }
     * if (busquedaSituacionesDTO.getMotivoContactoNomencladora()==0){
     * Param+= " s.motivoContactoNomencladora = :"+busquedaSituacionesDTO.
     * getMotivoContactoNomencladora()+" and ";
     * }
     * Notification.show(" "+Param);
     * 
     * System.out.println(Param);
     * //return sr.findByParametros();
     * List<Situacion> result = new ArrayList<Situacion>();
     * return result;
     * 
     * 
     * }
     */

}