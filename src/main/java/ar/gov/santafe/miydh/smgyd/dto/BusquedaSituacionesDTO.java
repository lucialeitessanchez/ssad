package ar.gov.santafe.miydh.smgyd.dto;

import java.time.LocalDate;

import ar.gov.santafe.miydh.smgyd.data.Ficha;

public class BusquedaSituacionesDTO {
    private int situacionId;
    private Ficha ficha;
    private Integer motivoContactoNomencladora;
    private LocalDate fechaDesde;
    private LocalDate fechaHasta;
    private Integer localidad;
    private Integer equipo;
    private String nrodoc;

    public BusquedaSituacionesDTO() {

    }

    public BusquedaSituacionesDTO(int situacionId, Ficha ficha, Integer motivoContactoNomencladora, LocalDate fechaDesde,
            LocalDate fechaHasta, Integer localidad, Integer equipo, String nrodoc) {
        this.situacionId = situacionId;
        this.ficha = ficha;
        this.motivoContactoNomencladora = motivoContactoNomencladora;
        this.fechaDesde = fechaDesde;
        this.fechaHasta = fechaHasta;
        this.localidad = localidad;
        this.equipo = equipo;
        this.nrodoc = nrodoc;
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

  
    public Integer getMotivoContactoNomencladora() {
        return this.motivoContactoNomencladora;
    }

    public void setMotivoContactoNomencladora(Integer motivoContactoNomencladora) {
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

    public Integer getLocalidad() {
        return this.localidad;
    }

    public void setLocalidad(Integer localidad) {
        this.localidad = localidad;
    }

    public Integer getEquipo() {
        return this.equipo;
    }

    public void setEquipo(Integer equipo) {
        this.equipo = equipo;
    }

    public String getNrodoc() {
        return nrodoc;
    }

    public void setNrodoc(String nrodoc) {
        this.nrodoc = nrodoc;
    }
}
