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
public class RespuestaDerivacion {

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
    private Integer respuestaDerivacionId;

    @Column(nullable = false)
    private LocalDate fechaRespuesta;

    @Column(columnDefinition = "varchar(max)")
    private String respuesta;

    @Column
    private String observaciones;

    @Column(nullable = false)
    private LocalDate fechaAlta;

    @Column
    private LocalDate fechaBaja;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "derivacion_derivacion_id", nullable = false)
    private Derivacion derivacionDerivacion;

    public Integer getRespuestaDerivacionId() {
        return respuestaDerivacionId;
    }

    public void setRespuestaDerivacionId(final Integer respuestaDerivacionId) {
        this.respuestaDerivacionId = respuestaDerivacionId;
    }

    public LocalDate getFechaRespuesta() {
        return fechaRespuesta;
    }

    public void setFechaRespuesta(final LocalDate fechaRespuesta) {
        this.fechaRespuesta = fechaRespuesta;
    }

    public String getRespuesta() {
        return respuesta;
    }

    public void setRespuesta(final String respuesta) {
        this.respuesta = respuesta;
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

    public LocalDate getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(final LocalDate fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public Derivacion getDerivacionDerivacion() {
        return derivacionDerivacion;
    }

    public void setDerivacionDerivacion(final Derivacion derivacionDerivacion) {
        this.derivacionDerivacion = derivacionDerivacion;
    }

}