package ar.gov.santafe.miydh.smgyd.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;
import java.util.Set;


@Entity
public class Localidad {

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
    private Integer localidadId;

    @Column(nullable = false)
    private String localidad;

    @Column(nullable = false)
    private Integer deptoId;

    @Column
    private String departamento;

    @OneToMany(mappedBy = "localidadLocalidad")
    private Set<Institucion> localidadLocalidadInstitucions;

    @OneToMany(mappedBy = "localidadLocalidadIdResidencia")
    private Set<Persona> localidadLocalidadIdResidenciaPersonae;

    @OneToMany(mappedBy = "localidadLocalidad")
    private Set<Persona> localidadLocalidadPersonae;

    @OneToMany(mappedBy = "localidadLocalidad")
    private Set<Equipo> localidadLocalidadEquipoes;

    public Integer getLocalidadId() {
        return localidadId;
    }

    public void setLocalidadId(final Integer localidadId) {
        this.localidadId = localidadId;
    }

    public String getLocalidad() {
        return localidad;
    }

    public void setLocalidad(final String localidad) {
        this.localidad = localidad;
    }

    public Integer getDeptoId() {
        return deptoId;
    }

    public void setDeptoId(final Integer deptoId) {
        this.deptoId = deptoId;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(final String departamento) {
        this.departamento = departamento;
    }

    public Set<Institucion> getLocalidadLocalidadInstitucions() {
        return localidadLocalidadInstitucions;
    }

    public void setLocalidadLocalidadInstitucions(
            final Set<Institucion> localidadLocalidadInstitucions) {
        this.localidadLocalidadInstitucions = localidadLocalidadInstitucions;
    }

    public Set<Persona> getLocalidadLocalidadIdResidenciaPersonae() {
        return localidadLocalidadIdResidenciaPersonae;
    }

    public void setLocalidadLocalidadIdResidenciaPersonae(
            final Set<Persona> localidadLocalidadIdResidenciaPersonae) {
        this.localidadLocalidadIdResidenciaPersonae = localidadLocalidadIdResidenciaPersonae;
    }

    public Set<Persona> getLocalidadLocalidadPersonae() {
        return localidadLocalidadPersonae;
    }

    public void setLocalidadLocalidadPersonae(final Set<Persona> localidadLocalidadPersonae) {
        this.localidadLocalidadPersonae = localidadLocalidadPersonae;
    }

    public Set<Equipo> getLocalidadLocalidadEquipoes() {
        return localidadLocalidadEquipoes;
    }

    public void setLocalidadLocalidadEquipoes(final Set<Equipo> localidadLocalidadEquipoes) {
        this.localidadLocalidadEquipoes = localidadLocalidadEquipoes;
    }

}