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
import java.time.OffsetDateTime;


@Entity
public class Educacion {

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
    private Integer educacionId;

    @Column
    private Boolean cursaActualmente;

    @Column
    private String tallerCual;
    
    @Column
    private Boolean sabeDelEempa;

    @Column
    private String observacionesEempa;

    @Column
    private String observaciones;

    @Column
    private OffsetDateTime fechaBaja;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "persona_id")
    private Persona personaPersona;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ficha_id")
    private Ficha ficha;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "nivel_estudios_nomencladora_id")
    private Nomencladora nivelEstudiosNomencladora;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "max_nivel_estudios_nomencladora_id")
    private Nomencladora maxNivelEstudiosNomencladora;

    public Educacion(Ficha aFicha,Persona aPersona) {
        this.ficha=aFicha;
        this.personaPersona=aPersona;
    }

    public Educacion() {
        
    }

    public Integer getEducacionId() {
        return educacionId;
    }

    public void setEducacionId(final Integer educacionId) {
        this.educacionId = educacionId;
    }

    public Boolean getCursaActualmente() {
        return cursaActualmente;
    }

    public void setCursaActualmente(final Boolean cursaActualmente) {
        this.cursaActualmente = cursaActualmente;
    }

    public String getTallerCual() {
        return tallerCual;
    }

    public void setTallerCual(final String tallerCual) {
        this.tallerCual = tallerCual;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(final String observaciones) {
        this.observaciones = observaciones;
    }

    public Boolean getSabeDelEempa() {
        return sabeDelEempa;
    }

    public void setSabeDelEempa(final Boolean sabeDelEempa) {
        this.sabeDelEempa = sabeDelEempa;
    }

    public String getObservacionesEempa() {
        return observacionesEempa;
    }

    public void setObservacionesEempa(final String observacionesEempa) {
        this.observacionesEempa = observacionesEempa;
    }

    public OffsetDateTime getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(final OffsetDateTime fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public Persona getPersonaPersona() {
        return personaPersona;
    }

    public void setPersonaPersona(final Persona personaPersona) {
        this.personaPersona = personaPersona;
    }

    public Ficha getFicha() {
        return ficha;
    }

    public void setFicha(final Ficha ficha) {
        this.ficha = ficha;
    }

    public Nomencladora getNivelEstudiosNomencladora() {
        return nivelEstudiosNomencladora;
    }

    public void setNivelEstudiosNomencladora(final Nomencladora nivelEstudiosNomencladora) {
        this.nivelEstudiosNomencladora = nivelEstudiosNomencladora;
    }

    public Nomencladora getMaxNivelEstudiosNomencladora() {
        return maxNivelEstudiosNomencladora;
    }

    public void setMaxNivelEstudiosNomencladora(final Nomencladora maxNivelEstudiosNomencladora) {
        this.maxNivelEstudiosNomencladora = maxNivelEstudiosNomencladora;
    }

}