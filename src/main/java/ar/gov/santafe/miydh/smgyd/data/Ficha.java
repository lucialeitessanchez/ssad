package ar.gov.santafe.miydh.smgyd.data;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Ficha {
    @Id
    @GeneratedValue(strategy =GenerationType.AUTO)
    private Long id;
    private LocalDate fechaCreacion;
    private LocalDate fechaBaja;
    private String dni;

    public Ficha(){

    }

    public Ficha(LocalDate fechaCreacion, LocalDate fechaBaja, String dni) {
        this.fechaCreacion = fechaCreacion;
        this.fechaBaja = fechaBaja;
        this.dni = dni;
    }
    public Long getId() {
        return id;
    }
    public LocalDate getFechaCreacion() {
        return fechaCreacion;
    }
    public void setFechaCreacion(LocalDate fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
    public LocalDate getFechaBaja() {
        return fechaBaja;
    }
    public void setFechaBaja(LocalDate fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }
    
    
}
