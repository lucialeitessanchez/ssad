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
public class PersonaConviviente {

    @Id
    @Column(nullable = false, updatable = false)
    /*@SequenceGenerator(
            name = "primary_sequence",
            sequenceName = "primary_sequence",
            allocationSize = 1,
            initialValue = 10000
    )
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "primary_sequence"
    )*/
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer personaConvivienteId;

    @Column
    private String observaciones;

    @Column
    private LocalDate fechaBaja;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ficha_id")
    private Ficha ficha;

    //acá va la persona en sí, con los datos de su persona, no la del titular de ficha
    @ManyToOne(fetch = FetchType.LAZY)//se deja por la clave fornánea 5/8/24 se cargaba cualquier perona y modificaba el resto, no siempre tienen el dni
    @JoinColumn(name = "persona_id")
    private Persona persona;

    @Column(length = 10)
    private String dni;

    @Column
    private String nombres;

    @Column
    private String apellidos;

    @Column
    private String vinculo;

    public Integer getPersonaConvivienteId() {
        return personaConvivienteId;
    }

    public void setPersonaConvivienteId(final Integer personaConvivienteId) {
        this.personaConvivienteId = personaConvivienteId;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(final String observaciones) {
        this.observaciones = observaciones;
    }

    public LocalDate getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(final LocalDate fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public Ficha getFicha() {
        return ficha;
    }

    public void setFicha(final Ficha ficha) {
        this.ficha = ficha;
    }

    public Persona getPersona() {
        return persona;
    }

    public void setPersona(final Persona persona) {
        this.persona = persona;
    }

    public String getVinculo() {
        return vinculo;
    }

    public void setVinculo(String vinculo) {
        this.vinculo = vinculo;
    }
  
    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    
    public PersonaConviviente(String observaciones, Ficha ficha,
            Persona persona, String dni, String nombres, String apellidos, String vinculo) {
        this.observaciones = observaciones;
        this.ficha = ficha;
        this.persona = persona;
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.vinculo = vinculo;
    }

    public PersonaConviviente(){
        
    }
}