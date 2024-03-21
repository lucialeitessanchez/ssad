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
public class Rol {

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
    private Integer rolId;

    @Column(nullable = false)
    private String rol;

    @OneToMany(mappedBy = "rolRol")
    private Set<Usuario> rolRolUsuarios;

    public Integer getRolId() {
        return rolId;
    }

    public void setRolId(final Integer rolId) {
        this.rolId = rolId;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(final String rol) {
        this.rol = rol;
    }

    public Set<Usuario> getRolRolUsuarios() {
        return rolRolUsuarios;
    }

    public void setRolRolUsuarios(final Set<Usuario> rolRolUsuarios) {
        this.rolRolUsuarios = rolRolUsuarios;
    }

}