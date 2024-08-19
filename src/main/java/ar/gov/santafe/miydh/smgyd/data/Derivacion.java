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
import java.time.LocalDateTime;

@Entity
public class Derivacion {

    @Id
    @Column(nullable = false, updatable = false)
    /*@SequenceGenerator(name = "primary_sequence", sequenceName = "primary_sequence", allocationSize = 1, initialValue = 10000)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "primary_sequence")*/
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer derivacionId;

    @Column
    private LocalDate fechaDerivacion;

    @Column
    private String motivo;

    @Column
    private LocalDateTime fechaAlta;

    @Column
    private LocalDateTime fechaBaja;


    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "equipo_id_origen_id")
    private Equipo equipoIdOrigen;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "equipo_id_destino_id")
    private Equipo equipoIdDestino;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "situacion_id")
    private Situacion situacion;

    @Column
    private String institucionDestino;

    public Derivacion() {

    }

    public Derivacion(LocalDate aFechaDerivacion, LocalDateTime aFechaAlta,
            String aMotivo, Equipo aEquipoIdOrigen, Equipo aEquipoIdDestino,
            String anInstitucionDestino,Situacion aSituacion) {
        this.fechaDerivacion = aFechaDerivacion;
        this.motivo = aMotivo;
        this.equipoIdOrigen = aEquipoIdOrigen;
        this.equipoIdDestino = aEquipoIdDestino;
        this.institucionDestino = anInstitucionDestino;
        this.fechaAlta = LocalDateTime.now();
        this.situacion=aSituacion;

    }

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

    public LocalDateTime getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(final LocalDateTime fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public LocalDateTime getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(final LocalDateTime fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public Equipo getEquipoIdOrigen() {
        return equipoIdOrigen;
    }

    public void setEquipoIdOrigen(final Equipo equipoIdOrigen) {
        this.equipoIdOrigen = equipoIdOrigen;
    }

    public Equipo getEquipoIdDestino() {
        return equipoIdDestino;
    }

    public void setEquipoIdDestino(final Equipo equipoIdDestino) {
        this.equipoIdDestino = equipoIdDestino;
    }

    public String getInstitucionDestino() {
        return institucionDestino;
    }

    public void setInstitucionDestino(String institucionDestino) {
        this.institucionDestino = institucionDestino;
    }

    public Situacion getSituacion() {
        return situacion;
    }

    public void setSituacion(Situacion situacion) {
        this.situacion = situacion;
    }

}