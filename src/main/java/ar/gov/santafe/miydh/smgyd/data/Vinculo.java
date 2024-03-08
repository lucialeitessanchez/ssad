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
public class Vinculo {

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
    private Integer vinculoId;

    @Column(nullable = false)
    private String vinculo;

    @OneToMany(mappedBy = "vinculoVinculo")
    private Set<PersonaConviviente> vinculoVinculoPersonaConvivientes;

    public Integer getVinculoId() {
        return vinculoId;
    }

    public void setVinculoId(final Integer vinculoId) {
        this.vinculoId = vinculoId;
    }

    public String getVinculo() {
        return vinculo;
    }

    public void setVinculo(final String vinculo) {
        this.vinculo = vinculo;
    }

    public Set<PersonaConviviente> getVinculoVinculoPersonaConvivientes() {
        return vinculoVinculoPersonaConvivientes;
    }

    public void setVinculoVinculoPersonaConvivientes(
            final Set<PersonaConviviente> vinculoVinculoPersonaConvivientes) {
        this.vinculoVinculoPersonaConvivientes = vinculoVinculoPersonaConvivientes;
    }

}