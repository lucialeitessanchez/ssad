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
public class PersonaConviviente {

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
    private Integer personaConvivienteId;

    @Column
    private String observaciones;

    @Column
    private LocalDate fechaBaja;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ficha_ficha_id", nullable = false)
    private Ficha fichaFicha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "persona_persona_id", nullable = false)
    private Persona personaPersona;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vinculo_vinculo_id", nullable = false)
    private Vinculo vinculoVinculo;

    public Integer getPersonaConvivienteId() {
        return personaConvivienteId;
    }

    public void setPersonaConvivienteId(final Integer personaConvivienteId) {
        this.personaConvivienteId = personaConvivienteId;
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

    public Ficha getFichaFicha() {
        return fichaFicha;
    }

    public void setFichaFicha(final Ficha fichaFicha) {
        this.fichaFicha = fichaFicha;
    }

    public Persona getPersonaPersona() {
        return personaPersona;
    }

    public void setPersonaPersona(final Persona personaPersona) {
        this.personaPersona = personaPersona;
    }

    public Vinculo getVinculoVinculo() {
        return vinculoVinculo;
    }

    public void setVinculoVinculo(final Vinculo vinculoVinculo) {
        this.vinculoVinculo = vinculoVinculo;
    }

}