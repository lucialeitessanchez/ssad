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
public class Situacion {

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
    private Integer situacionId;

    @Column
    private LocalDate fechaContacto;

    @Column
    private String descripcionSituacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_contacto_nomencladora_id")
    private Nomencladora tipoContactoNomencladora;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_motivo_contacto_nomencladora_id")
    private Nomencladora tipoMotivoContactoNomencladora;

    @Column
    private String observaciones;

    @Column
    private LocalDate fechaAlta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ficha_id")
    private Ficha ficha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipo_equipo_id")
    private Equipo equipoEquipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "integrante_equipo_integrante_equipo_id")
    private IntegranteEquipo integranteEquipoIntegranteEquipo;

    @OneToMany(mappedBy = "situacionSituacion")
    private Set<Intervencion> situacionSituacionIntervencions;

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

    public Ficha getFicha() {
        return ficha;
    }

    public void setFicha(final Ficha ficha) {
        this.ficha = ficha;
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

    public Set<Intervencion> getSituacionSituacionIntervencions() {
        return situacionSituacionIntervencions;
    }

    public void setSituacionSituacionIntervencions(
            final Set<Intervencion> situacionSituacionIntervencions) {
        this.situacionSituacionIntervencions = situacionSituacionIntervencions;
    }

    public Nomencladora getTipoContactoNomencladora() {
        return tipoContactoNomencladora;
    }

    public void setTipoContactoNomencladora(Nomencladora tipoContactoNomencladora) {
        this.tipoContactoNomencladora = tipoContactoNomencladora;
    }

    public Nomencladora getTipoMotivoContactoNomencladora() {
        return tipoMotivoContactoNomencladora;
    }

    public void setTipoMotivoContactoNomencladora(Nomencladora tipoMotivoContactoNomencladora) {
        this.tipoMotivoContactoNomencladora = tipoMotivoContactoNomencladora;
    }

}