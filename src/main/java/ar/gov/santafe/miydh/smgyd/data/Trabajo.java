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
public class Trabajo{
@Id
    @Column(nullable = false, updatable = false)
    /*@SequenceGenerator(
            name = "atributos_sequence",
            sequenceName = "atributos_sequence",
            allocationSize = 1,
            initialValue = 100
    )
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "primary_sequence"
    )*/
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long Id;

    @Column
    private Boolean trabajoFormal;

    @Column
    private String cupoLaboral;

    @Column
    private String lugarCupoLaboral;

    @Column
    private String diasHoraCupoLaboral;

    @Column
    private Boolean pensionNoContributiva;
  

    @Column
    private String cualCooperativa;

    @Column
    private String observaciones;

    @Column
    private LocalDate fechaBaja;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ficha_id")
    private Ficha ficha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "persona_id")
    private Persona personaPersona;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tipo_ingreso_nomencladora_id")
    private Nomencladora tipoIngresoNomencladora;

    public Trabajo(Ficha aFicha, Persona personaFicha) {
        this.ficha=aFicha;
        this.personaPersona=personaFicha;
    }

    public Trabajo(){

    }

    public Boolean getTrabajoFormal() {
        return trabajoFormal;
    }

    public void setTrabajoFormal(final Boolean trabajoFormal) {
        this.trabajoFormal = trabajoFormal;
    }

    public String getCupoLaboral() {
        return cupoLaboral;
    }

    public void setLugarCupoLaboral(final String lugarCupoLaboral) {
        this.lugarCupoLaboral = lugarCupoLaboral;
    }

    public String getLugarCupoLaboral() {
        return lugarCupoLaboral;
    }

    public void setDiasHoraCupoLaboral(final String diasHoraCupoLaboral) {
        this.diasHoraCupoLaboral = diasHoraCupoLaboral;
    }

    public String getDiasHoraCupoLaboral() {
        return diasHoraCupoLaboral;
    }
    

    public void setCupoLaboral(final String cupoLaboral) {
        this.cupoLaboral = cupoLaboral;
    }

    
    public Boolean getPensionNoContributiva() {
        return pensionNoContributiva;
    }

    public void setPensionNoContributiva(final Boolean pensionNoContributiva) {
        this.pensionNoContributiva = pensionNoContributiva;
    }

    public String getCualCooperativa() {
        return cualCooperativa;
    }

    public void setCualCooperativa(final String cualCooperativa) {
        this.cualCooperativa = cualCooperativa;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(final String observaciones) {
        this.observaciones = observaciones;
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

    public Persona getPersonaPersona() {
        return personaPersona;
    }

    public void setPersonaPersona(final Persona personaPersona) {
        this.personaPersona = personaPersona;
    }

    public Nomencladora getTipoIngresoNomencladora() {
        return tipoIngresoNomencladora;
    }

    public void setTipoIngresoNomencladora(final Nomencladora tipoIngresoNomencladora) {
        this.tipoIngresoNomencladora = tipoIngresoNomencladora;
    }

    public Long getId() {
        return Id;
    }

    public void setId(Long id) {
        Id = id;
    }

}