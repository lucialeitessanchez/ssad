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
import java.time.LocalDateTime;


@Entity
public class Intervencion {

    @Id
    @Column(nullable = false, updatable = false)
    /*@SequenceGenerator(
            name = "primary_sequence",
            sequenceName = "primary_sequence",
            allocationSize = 1,
            initialValue = 10000
    )
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "primary_sequence"
    )*/
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer intervencionId;

    @Column
    private LocalDate fechaIntervencion;

    @Column
    private String accionesASeguir;

    @Column
    private String observaciones;

    @Column(length = 15)
    private String tipo;

    @Column
    private Boolean estado;

    @Column
    private LocalDate fechaAlta;

    @Column
    private LocalDateTime fechaBaja;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "equipo_id")
    private Equipo equipo;

    @ManyToOne(fetch = FetchType.EAGER)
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

    public Intervencion(LocalDate fechaIntervencion2, Situacion situacionView, String accionesAseguir2, String observaciones2, Equipo equipoUsr,
            IntegranteEquipo integranteEquipoUsr, String aTipo) {
                this.fechaIntervencion=fechaIntervencion2;
                this.situacion=situacionView;
                this.accionesASeguir=accionesAseguir2;
                this.observaciones=observaciones2;
                this.equipo=equipoUsr;
                this.integranteEquipo=integranteEquipoUsr;
                this.tipo=aTipo;
                this.fechaAlta=LocalDate.now();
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

    public LocalDateTime getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(final LocalDateTime localDateTime) {
        this.fechaBaja = localDateTime;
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

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

}