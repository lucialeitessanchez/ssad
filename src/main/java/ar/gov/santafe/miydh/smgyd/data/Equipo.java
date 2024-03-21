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
import java.time.OffsetDateTime;
import java.util.Set;


@Entity
public class Equipo {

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
    private Integer equipoId;

    @Column(nullable = false)
    private String nombreEquipo;

    @Column(length = 155)
    private String mailEquipo;

    @Column
    private OffsetDateTime fechaBaja;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "localidad_localidad_id", nullable = false)
    private Localidad localidadLocalidad;

    @OneToMany(mappedBy = "equipoEquipo")
    private Set<IntegranteEquipo> equipoEquipoIntegranteEquipoes;

    @OneToMany(mappedBy = "equipoEquipo")
    private Set<Ficha> equipoEquipoFichas;

    @OneToMany(mappedBy = "equipoEquipo")
    private Set<Situacion> equipoEquipoSituacions;

    @OneToMany(mappedBy = "equipoEquipo")
    private Set<Intervencion> equipoEquipoIntervencions;

    @OneToMany(mappedBy = "equipoEquipoIdOrigen")
    private Set<Derivacion> equipoEquipoIdOrigenDerivacions;

    @OneToMany(mappedBy = "equipoEquipoIdDestino")
    private Set<Derivacion> equipoEquipoIdDestinoDerivacions;

    public Integer getEquipoId() {
        return equipoId;
    }

    public void setEquipoId(final Integer equipoId) {
        this.equipoId = equipoId;
    }

    public String getNombreEquipo() {
        return nombreEquipo;
    }

    public void setNombreEquipo(final String nombreEquipo) {
        this.nombreEquipo = nombreEquipo;
    }

    public String getMailEquipo() {
        return mailEquipo;
    }

    public void setMailEquipo(final String mailEquipo) {
        this.mailEquipo = mailEquipo;
    }

    public OffsetDateTime getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(final OffsetDateTime fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public Localidad getLocalidadLocalidad() {
        return localidadLocalidad;
    }

    public void setLocalidadLocalidad(final Localidad localidadLocalidad) {
        this.localidadLocalidad = localidadLocalidad;
    }

    public Set<IntegranteEquipo> getEquipoEquipoIntegranteEquipoes() {
        return equipoEquipoIntegranteEquipoes;
    }

    public void setEquipoEquipoIntegranteEquipoes(
            final Set<IntegranteEquipo> equipoEquipoIntegranteEquipoes) {
        this.equipoEquipoIntegranteEquipoes = equipoEquipoIntegranteEquipoes;
    }

    public Set<Ficha> getEquipoEquipoFichas() {
        return equipoEquipoFichas;
    }

    public void setEquipoEquipoFichas(final Set<Ficha> equipoEquipoFichas) {
        this.equipoEquipoFichas = equipoEquipoFichas;
    }

    public Set<Situacion> getEquipoEquipoSituacions() {
        return equipoEquipoSituacions;
    }

    public void setEquipoEquipoSituacions(final Set<Situacion> equipoEquipoSituacions) {
        this.equipoEquipoSituacions = equipoEquipoSituacions;
    }

    public Set<Intervencion> getEquipoEquipoIntervencions() {
        return equipoEquipoIntervencions;
    }

    public void setEquipoEquipoIntervencions(final Set<Intervencion> equipoEquipoIntervencions) {
        this.equipoEquipoIntervencions = equipoEquipoIntervencions;
    }

    public Set<Derivacion> getEquipoEquipoIdOrigenDerivacions() {
        return equipoEquipoIdOrigenDerivacions;
    }

    public void setEquipoEquipoIdOrigenDerivacions(
            final Set<Derivacion> equipoEquipoIdOrigenDerivacions) {
        this.equipoEquipoIdOrigenDerivacions = equipoEquipoIdOrigenDerivacions;
    }

    public Set<Derivacion> getEquipoEquipoIdDestinoDerivacions() {
        return equipoEquipoIdDestinoDerivacions;
    }

    public void setEquipoEquipoIdDestinoDerivacions(
            final Set<Derivacion> equipoEquipoIdDestinoDerivacions) {
        this.equipoEquipoIdDestinoDerivacions = equipoEquipoIdDestinoDerivacions;
    }

}