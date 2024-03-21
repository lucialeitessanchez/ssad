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
public class CondicionVida {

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
    private Integer condicionVidaId;

    @Column(nullable = false)
    private String descripcion;

    @OneToMany(mappedBy = "condicionVidaCondicionVida")
    private Set<Ficha> condicionVidaCondicionVidaFichas;

    public Integer getCondicionVidaId() {
        return condicionVidaId;
    }

    public void setCondicionVidaId(final Integer condicionVidaId) {
        this.condicionVidaId = condicionVidaId;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(final String descripcion) {
        this.descripcion = descripcion;
    }

    public Set<Ficha> getCondicionVidaCondicionVidaFichas() {
        return condicionVidaCondicionVidaFichas;
    }

    public void setCondicionVidaCondicionVidaFichas(
            final Set<Ficha> condicionVidaCondicionVidaFichas) {
        this.condicionVidaCondicionVidaFichas = condicionVidaCondicionVidaFichas;
    }

}