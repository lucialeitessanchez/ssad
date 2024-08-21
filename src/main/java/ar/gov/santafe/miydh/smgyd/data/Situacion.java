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
public class Situacion {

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
    private Integer situacionId;

    @Column
    private LocalDate fechaContacto;

    @Column
    private String referencia;

    @Column
    private String descripcionSituacion;

    @Column
    private String observaciones;

    @Column
    private LocalDate fechaAlta;

    @Column
    private LocalDate fechaBaja;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ficha_id")
    private Ficha ficha;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "equipo_id")
    private Equipo equipo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "integrante_equipo_id")
    private IntegranteEquipo integranteEquipo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tipo_contacto_nomencladora")
    private Nomencladora tipoContactoNomencladora;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "motivo_contacto_nomencladora")
    private Nomencladora motivoContactoNomencladora;

    public Situacion(){

    }

    public Situacion(Ficha aFicha, String aReferencia, LocalDate aFechaContacto, String aDescripcionSituacion, String aObservaciones, Equipo aEquipo,IntegranteEquipo aIntegranteEquipo, Nomencladora aTipoContactoNomencladora, Nomencladora aMotivoContactoNomencladora) {
        this.ficha=aFicha;
        this.fechaContacto=aFechaContacto;
        this.referencia=aReferencia;
        this.descripcionSituacion=aDescripcionSituacion;
        this.observaciones=aObservaciones;
        this.equipo=aEquipo;
        this.integranteEquipo=aIntegranteEquipo;
        this.tipoContactoNomencladora=aTipoContactoNomencladora;
        this.motivoContactoNomencladora=aMotivoContactoNomencladora;
        this.fechaAlta=LocalDate.now();

    }

    public Integer getSituacionId() {
        return situacionId;
    }

    public void setSituacionId(final Integer situacionId) {
        this.situacionId = situacionId;
    }

    public LocalDate getFechaContacto() {
        return fechaContacto;
    }

    public void setFechaContacto(final LocalDate fechaContacto) {
        this.fechaContacto = fechaContacto;
    }

    public String getDescripcionSituacion() {
        return descripcionSituacion;
    }

    public void setDescripcionSituacion(final String descripcionSituacion) {
        this.descripcionSituacion = descripcionSituacion;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(final String observaciones) {
        this.observaciones = observaciones;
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
    
    public Ficha getFicha() {
        return ficha;
    }

    public void setFicha(final Ficha ficha) {
        this.ficha = ficha;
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

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

    public Nomencladora getTipoContactoNomencladora() {
        return tipoContactoNomencladora;
    }

    public void setTipoContactoNomencladora(final Nomencladora tipoContactoNomencladora) {
        this.tipoContactoNomencladora = tipoContactoNomencladora;
    }
   
    public Nomencladora getMotivoContactoNomencladora() {
        return motivoContactoNomencladora;
    }

    public void setMotivoContactoNomencladora(final Nomencladora motivoContactoNomencladora) {
        this.motivoContactoNomencladora = motivoContactoNomencladora;
    }
}