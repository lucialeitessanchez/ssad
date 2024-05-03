package ar.gov.santafe.miydh.smgyd.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import java.time.LocalDate;


@Entity
public class Beneficio {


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
    private Integer beneficioId;

    @Column(name = "beneficio_sino", columnDefinition = "ENUM('SI', 'NO', 'EN TRAMITE')")
    private String beneficioSino;


    @Column
    private LocalDate fechaInicioCobro;

    @Column(length = 110)
    private String nroExpte5110;

    @Column
    private String obsStafeMas;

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
    @JoinColumn(name = "tipo_beneficio_nomencladora")
    private Nomencladora tipoBeneficioNomencladora;

    public Beneficio(Ficha aFicha, Persona personaFicha) {
        this.ficha=aFicha;
        this.personaPersona=personaFicha;
    }

    public Beneficio(){

    }

    
    public Integer getBeneficioId() {
        return beneficioId;
    }

    public void setBeneficioId(final Integer beneficioId) {
        this.beneficioId = beneficioId;
    }

    public String getBeneficioSino() {
        return beneficioSino;
    }
    
    public void setBeneficioSino(String beneficioSino) {
        this.beneficioSino = beneficioSino;
    }

    public LocalDate getFechaInicioCobro() {
        return fechaInicioCobro;
    }

    public void setFechaInicioCobro(final LocalDate fechaInicioCobro) {
        this.fechaInicioCobro = fechaInicioCobro;
    }

    public String getNroExpte5110() {
        return nroExpte5110;
    }

    public void setNroExpte5110(final String nroExpte5110) {
        this.nroExpte5110 = nroExpte5110;
    }

    public String getObsStafeMas() {
        return obsStafeMas;
    }

    public void setObsStafeMas(final String obsStafeMas) {
        this.obsStafeMas = obsStafeMas;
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

    public Nomencladora getTipoBeneficioNomencladora() {
        return tipoBeneficioNomencladora;
    }

    public void setTipoBeneficioNomencladora(final Nomencladora tipoBeneficioNomencladora) {
        this.tipoBeneficioNomencladora = tipoBeneficioNomencladora;
    }

    
}