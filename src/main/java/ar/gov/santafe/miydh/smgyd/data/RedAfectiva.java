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
public class RedAfectiva {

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
    private Integer redAfectivaId;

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

    public RedAfectiva(Ficha aFicha, Persona personaFicha) {
        this.ficha=aFicha;
        this.personaPersona=personaFicha;
    }

    public Integer getRedAfectivaId() {
        return redAfectivaId;
    }

    public void setRedAfectivaId(final Integer redAfectivaId) {
        this.redAfectivaId = redAfectivaId;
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

}