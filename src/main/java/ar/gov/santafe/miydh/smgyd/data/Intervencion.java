package ar.gov.santafe.miydh.smgyd.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import java.time.LocalDate;


@Entity
public class Intervencion {

    @Id
    @Column(nullable = false, updatable = false)
    @SequenceGenerator(
            name = "primary_sequence",
            sequenceName = "primary_sequence",
            allocationSize = 1,
            initialValue = 10000
    )
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "primary_sequence"
    )
    private Integer intervencionId;

    @Column
    private LocalDate fechaIntervencion;

    @Column
    private String descripcionSituacion;

    @Column
    private String accionesASeguir;

    @Column
    private String observaciones;

    @Column
    private Boolean estado;

    @Column
    private LocalDate fechaAlta;

    @Column
    private LocalDate fechaBaja;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipo_id")
    private Equipo equipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "integrante_equipo_id")
    private IntegranteEquipo integranteEquipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "situacion_id")
    private Situacion situacion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tipo_intervencion_nomencladora")
    private Nomencladora tipoIntervencionNomencladora;

    public Intervencion(){

    }

    public Integer getIntervencionId() {
        return intervencionId;
    }

    public void setIntervencionId(final Integer intervencionId) {
        this.intervencionId = intervencionId;
    }

    public LocalDate getFechaIntervencion() {
        return fechaIntervencion;
    }

    public void setFechaIntervencion(final LocalDate fechaIntervencion) {
        this.fechaIntervencion = fechaIntervencion;
    }

    public String getDescripcionSituacion() {
        return descripcionSituacion;
    }

    public void setDescripcionSituacion(final String descripcionSituacion) {
        this.descripcionSituacion = descripcionSituacion;
    }

    public String getAccionesASeguir() {
        return accionesASeguir;
    }

    public void setAccionesASeguir(final String accionesASeguir) {
        this.accionesASeguir = accionesASeguir;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(final String observaciones) {
        this.observaciones = observaciones;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(final Boolean estado) {
        this.estado = estado;
    }

    public LocalDate getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(final LocalDate fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public LocalDate getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(final LocalDate fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public Equipo getEquipo() {
        return equipo;
    }

    public void setEquipo(final Equipo equipo) {
        this.equipo = equipo;
    }

    public IntegranteEquipo getIntegranteEquipo() {
        return integranteEquipo;
    }

    public void setIntegranteEquipo(
            final IntegranteEquipo integranteEquipo) {
        this.integranteEquipo = integranteEquipo;
    }

    public Situacion getSituacion() {
        return situacion;
    }

    public void setSituacion(final Situacion situacion) {
        this.situacion = situacion;
    }

    public Nomencladora getTipoIntervencionNomencladora() {
        return tipoIntervencionNomencladora;
    }

    public void setTipoIntervencionNomencladora(final Nomencladora tipoIntervencionNomencladora) {
        this.tipoIntervencionNomencladora = tipoIntervencionNomencladora;
    }

}