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
public class Equipo {

    @Id
    @Column(nullable = false, updatable = false)
    /*@SequenceGenerator(name = "primary_sequence", sequenceName = "primary_sequence", allocationSize = 1, initialValue = 10000)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "primary_sequence")*/
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer equipoId;

    @Column
    private String nombreEquipo;

    @Column(length = 155)
    private String mailEquipo;

    @Column
    private LocalDateTime fechaBaja;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "localidad_id")
    
    private Localidad localidad;

    public Equipo(String nombreEquipo2, String mailEquipo2, Localidad equipoLocalidadComboBox) {

        this.nombreEquipo = nombreEquipo2;
        this.mailEquipo = mailEquipo2;
        this.localidad = equipoLocalidadComboBox;
       
    }

    public Equipo() {

    }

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

    public LocalDateTime getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(final LocalDateTime fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public Localidad getLocalidad() {
        return localidad;
    }

    public void setLocalidadLocalidad(final Localidad localidad) {
        this.localidad = localidad;
    }

}