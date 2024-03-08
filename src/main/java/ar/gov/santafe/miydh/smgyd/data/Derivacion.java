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
import java.time.OffsetDateTime;
import java.util.Set;


@Entity
public class Derivacion {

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
    private Integer derivacionId;

    @Column(nullable = false)
    private LocalDate fechaDerivacion;

    @Column(columnDefinition = "varchar(max)")
    private String motivo;

    @Column(nullable = false, columnDefinition = "datetime2")
    private OffsetDateTime fechaAlta;

    @Column
    private OffsetDateTime fechaBaja;

    @Column(length = 45)
    private String observaciones;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipo_equipo_id_origen_id", nullable = false)
    private Equipo equipoEquipoIdOrigen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipo_equipo_id_destino_id")
    private Equipo equipoEquipoIdDestino;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "institucion_institucion_id_destino_id")
    private Institucion institucionInstitucionIdDestino;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "intervencion_intervencion_id", nullable = false)
    private Intervencion intervencionIntervencion;

    @OneToMany(mappedBy = "derivacionDerivacion")
    private Set<RespuestaDerivacion> derivacionDerivacionRespuestaDerivacions;

    public Integer getDerivacionId() {
        return derivacionId;
    }

    public void setDerivacionId(final Integer derivacionId) {
        this.derivacionId = derivacionId;
    }

    public LocalDate getFechaDerivacion() {
        return fechaDerivacion;
    }

    public void setFechaDerivacion(final LocalDate fechaDerivacion) {
        this.fechaDerivacion = fechaDerivacion;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(final String motivo) {
        this.motivo = motivo;
    }

    public OffsetDateTime getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(final OffsetDateTime fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public OffsetDateTime getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(final OffsetDateTime fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(final String observaciones) {
        this.observaciones = observaciones;
    }

    public Equipo getEquipoEquipoIdOrigen() {
        return equipoEquipoIdOrigen;
    }

    public void setEquipoEquipoIdOrigen(final Equipo equipoEquipoIdOrigen) {
        this.equipoEquipoIdOrigen = equipoEquipoIdOrigen;
    }

    public Equipo getEquipoEquipoIdDestino() {
        return equipoEquipoIdDestino;
    }

    public void setEquipoEquipoIdDestino(final Equipo equipoEquipoIdDestino) {
        this.equipoEquipoIdDestino = equipoEquipoIdDestino;
    }

    public Institucion getInstitucionInstitucionIdDestino() {
        return institucionInstitucionIdDestino;
    }

    public void setInstitucionInstitucionIdDestino(
            final Institucion institucionInstitucionIdDestino) {
        this.institucionInstitucionIdDestino = institucionInstitucionIdDestino;
    }

    public Intervencion getIntervencionIntervencion() {
        return intervencionIntervencion;
    }

    public void setIntervencionIntervencion(final Intervencion intervencionIntervencion) {
        this.intervencionIntervencion = intervencionIntervencion;
    }

    public Set<RespuestaDerivacion> getDerivacionDerivacionRespuestaDerivacions() {
        return derivacionDerivacionRespuestaDerivacions;
    }

    public void setDerivacionDerivacionRespuestaDerivacions(
            final Set<RespuestaDerivacion> derivacionDerivacionRespuestaDerivacions) {
        this.derivacionDerivacionRespuestaDerivacions = derivacionDerivacionRespuestaDerivacions;
    }

}