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


@Entity
public class Usuario {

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
    private Integer usuarioId;

    @Column
    private Integer integranteEquipoPersonaPersonaId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "persona_persona_id", nullable = false)
    private Persona personaPersona;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "integrante_equipo_integrante_equipo_id", nullable = false)
    private IntegranteEquipo integranteEquipoIntegranteEquipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rol_rol_id", nullable = false)
    private Rol rolRol;

    public Integer getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(final Integer usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Integer getIntegranteEquipoPersonaPersonaId() {
        return integranteEquipoPersonaPersonaId;
    }

    public void setIntegranteEquipoPersonaPersonaId(
            final Integer integranteEquipoPersonaPersonaId) {
        this.integranteEquipoPersonaPersonaId = integranteEquipoPersonaPersonaId;
    }

    public Persona getPersonaPersona() {
        return personaPersona;
    }

    public void setPersonaPersona(final Persona personaPersona) {
        this.personaPersona = personaPersona;
    }

    public IntegranteEquipo getIntegranteEquipoIntegranteEquipo() {
        return integranteEquipoIntegranteEquipo;
    }

    public void setIntegranteEquipoIntegranteEquipo(
            final IntegranteEquipo integranteEquipoIntegranteEquipo) {
        this.integranteEquipoIntegranteEquipo = integranteEquipoIntegranteEquipo;
    }

    public Rol getRolRol() {
        return rolRol;
    }

    public void setRolRol(final Rol rolRol) {
        this.rolRol = rolRol;
    }

}