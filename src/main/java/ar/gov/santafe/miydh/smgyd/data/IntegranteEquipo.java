package ar.gov.santafe.miydh.smgyd.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;
import java.time.LocalDate;
import java.util.Set;

@Entity
public class IntegranteEquipo {

    @Id
    @Column(nullable = false, updatable = false)
    @SequenceGenerator(name = "primary_sequence", sequenceName = "primary_sequence", allocationSize = 1, initialValue = 10000)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "primary_sequence")
    private Integer integranteEquipoId;

    @Column
    private LocalDate fechaAlta;

    @Column
    private LocalDate fechaBaja;

    @Column
    private String nombres;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipo_equipo_id")
    private Equipo equipoEquipo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "persona_id")
    private Persona personaPersona;

    @OneToMany(mappedBy = "fichaId")
    private Set<Ficha> integranteEquipoIntegranteEquipoFichas;

    @OneToMany(mappedBy = "situacionId")
    private Set<Situacion> integranteEquipoIntegranteEquipoSituacions;

    @OneToMany(mappedBy = "intervencionId")
    private Set<Intervencion> integranteEquipoIntegranteEquipoIntervencions;

   
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User user;
    public IntegranteEquipo() {

    }

    public IntegranteEquipo(String nombres, Equipo equipoEquipo, User userId) {
        this.nombres = nombres;
        this.equipoEquipo = equipoEquipo;
        this.user = userId;
    }

    public Integer getIntegranteEquipoId() {
        return integranteEquipoId;
    }

    public void setIntegranteEquipoId(final Integer integranteEquipoId) {
        this.integranteEquipoId = integranteEquipoId;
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

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public Equipo getEquipoEquipo() {
        return equipoEquipo;
    }

    public void setEquipoEquipo(final Equipo equipoEquipo) {
        this.equipoEquipo = equipoEquipo;
    }

    public Persona getPersonaPersona() {
        return personaPersona;
    }

    public void setPersonaPersona(final Persona personaPersona) {
        this.personaPersona = personaPersona;
    }

    public Set<Ficha> getIntegranteEquipoIntegranteEquipoFichas() {
        return integranteEquipoIntegranteEquipoFichas;
    }

    public void setIntegranteEquipoIntegranteEquipoFichas(
            final Set<Ficha> integranteEquipoIntegranteEquipoFichas) {
        this.integranteEquipoIntegranteEquipoFichas = integranteEquipoIntegranteEquipoFichas;
    }

    public Set<Situacion> getIntegranteEquipoIntegranteEquipoSituacions() {
        return integranteEquipoIntegranteEquipoSituacions;
    }

    public void setIntegranteEquipoIntegranteEquipoSituacions(
            final Set<Situacion> integranteEquipoIntegranteEquipoSituacions) {
        this.integranteEquipoIntegranteEquipoSituacions = integranteEquipoIntegranteEquipoSituacions;
    }

    public Set<Intervencion> getIntegranteEquipoIntegranteEquipoIntervencions() {
        return integranteEquipoIntegranteEquipoIntervencions;
    }

    public void setIntegranteEquipoIntegranteEquipoIntervencions(
            final Set<Intervencion> integranteEquipoIntegranteEquipoIntervencions) {
        this.integranteEquipoIntegranteEquipoIntervencions = integranteEquipoIntegranteEquipoIntervencions;
    }
    

    public User getIntegranteEquipoIntegranteEquipoUsuarios() {
        return user;
    }

    public void setIntegranteEquipoIntegranteEquipoUsuarios(User integranteEquipoIntegranteEquipoUsuarios) {
        this.user = integranteEquipoIntegranteEquipoUsuarios;
    }

    

}