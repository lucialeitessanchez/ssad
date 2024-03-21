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
import java.time.LocalDate;
import java.util.Set;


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

    @Column(nullable = false)
    private LocalDate fechaIntervencion;

    @Column(nullable = false)
    private String descripcionSituacion;

    @Column
    private String accionesASeguir;

    @Column
    private String observaciones;

    @Column(nullable = false)
    private Boolean estado;

    @Column(nullable = false)
    private LocalDate fechaAlta;

    @Column
    private LocalDate fechaBaja;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "persona_persona_id", nullable = false)
    private Persona personaPersona;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipo_equipo_id", nullable = false)
    private Equipo equipoEquipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "integrante_equipo_integrante_equipo_id", nullable = false)
    private IntegranteEquipo integranteEquipoIntegranteEquipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "situacion_situacion_id", nullable = false)
    private Situacion situacionSituacion;

    private Nomencladora tipoIntervencionNomencladora;

    @OneToMany(mappedBy = "intervencionIntervencion")
    private Set<Derivacion> intervencionIntervencionDerivacions;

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

    public Persona getPersonaPersona() {
        return personaPersona;
    }

    public void setPersonaPersona(final Persona personaPersona) {
        this.personaPersona = personaPersona;
    }

    public Equipo getEquipoEquipo() {
        return equipoEquipo;
    }

    public void setEquipoEquipo(final Equipo equipoEquipo) {
        this.equipoEquipo = equipoEquipo;
    }

    public IntegranteEquipo getIntegranteEquipoIntegranteEquipo() {
        return integranteEquipoIntegranteEquipo;
    }

    public void setIntegranteEquipoIntegranteEquipo(
            final IntegranteEquipo integranteEquipoIntegranteEquipo) {
        this.integranteEquipoIntegranteEquipo = integranteEquipoIntegranteEquipo;
    }

    public Situacion getSituacionSituacion() {
        return situacionSituacion;
    }

    public void setSituacionSituacion(final Situacion situacionSituacion) {
        this.situacionSituacion = situacionSituacion;
    }

    public Nomencladora getTipoIntervencionNomencladora() {
        return tipoIntervencionNomencladora;
    }

    public void setTipoIntervencionNomencladora(final Nomencladora tipoIntervencionNomencladora) {
        this.tipoIntervencionNomencladora = tipoIntervencionNomencladora;
    }

    public Set<Derivacion> getIntervencionIntervencionDerivacions() {
        return intervencionIntervencionDerivacions;
    }

    public void setIntervencionIntervencionDerivacions(
            final Set<Derivacion> intervencionIntervencionDerivacions) {
        this.intervencionIntervencionDerivacions = intervencionIntervencionDerivacions;
    }

}