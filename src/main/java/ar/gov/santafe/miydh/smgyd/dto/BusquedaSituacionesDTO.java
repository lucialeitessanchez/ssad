package ar.gov.santafe.miydh.smgyd.dto;

import java.time.LocalDate;

import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Localidad;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;

public class BusquedaSituacionesDTO {
    private int situacionId;
    private Ficha ficha;
    private Nomencladora motivoContactoNomencladora;
    private LocalDate fechaDesde;
    private LocalDate fechaHasta;
    private Localidad localidad;
    private Equipo equipo;
    private String nrodoc;
    private String apellido;

    public BusquedaSituacionesDTO() {

    }

    public BusquedaSituacionesDTO(int situacionId, Ficha ficha, Nomencladora motivoContactoNomencladora, LocalDate fechaDesde,
            LocalDate fechaHasta, Localidad localidad, Equipo equipo, String nrodoc, String apellido) {
        this.situacionId = situacionId;
        this.ficha = ficha;
        this.motivoContactoNomencladora = motivoContactoNomencladora;
        this.fechaDesde = fechaDesde;
        this.fechaHasta = fechaHasta;
        this.localidad = localidad;
        this.equipo = equipo;
        this.nrodoc = nrodoc;
        this.apellido = apellido;
    }

    public int getSituacionId() {
        return situacionId;
    }

    public void setSituacionId(int situacionId) {
        this.situacionId = situacionId;
    }

    public Ficha getFicha() {

        return this.ficha;
    }

    public void setFicha(Ficha ficha) {
        this.ficha = ficha;
    }

  
    public Nomencladora getMotivoContactoNomencladora() {
        return this.motivoContactoNomencladora;
    }

    public void setMotivoContactoNomencladora(Nomencladora motivoContactoNomencladora) {
        this.motivoContactoNomencladora = motivoContactoNomencladora;
    }

    public LocalDate getFechaDesde() {
        return this.fechaDesde;
    }

    public void setFechaDesde(LocalDate fechaDesde) {
        this.fechaDesde = fechaDesde;
    }

    public LocalDate getFechaHasta() {
        return this.fechaHasta;
    }

    public void setFechaHasta(LocalDate fechaHasta) {
        this.fechaHasta = fechaHasta;
    }

    public Localidad getLocalidad() {
        return this.localidad;
    }

    public void setLocalidad(Localidad localidad) {
        this.localidad = localidad;
    }

    public Equipo getEquipo() {
        return this.equipo;
    }

    public void setEquipo(Equipo equipo) {
        this.equipo = equipo;
    }

    public String getNrodoc() {
        return nrodoc;
    }

    public void setNrodoc(String nrodoc) {
        this.nrodoc = nrodoc;
    }
    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }
}
