package ar.gov.santafe.miydh.smgyd.data;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Educacion {
    @Id
    @GeneratedValue(strategy =GenerationType.AUTO)
    private Long id;
    private Boolean cursaActualmente;
    private String observaciones;
    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn(name = "nomencladora_id")
    private Nomencladora nivelEducacionNomencladora;
    public Educacion(Boolean cursaActualmente, String observaciones, Nomencladora nivelEducacionNomencladora) {
        this.cursaActualmente = cursaActualmente;
        this.observaciones = observaciones;
        this.nivelEducacionNomencladora = nivelEducacionNomencladora;
    }
    public Educacion() {
    }
    public Long getId() {
        return id;
    }
    public Boolean getCursaActualmente() {
        return cursaActualmente;
    }
    public void setCursaActualmente(Boolean cursaActualmente) {
        this.cursaActualmente = cursaActualmente;
    }
    public String getObservaciones() {
        return observaciones;
    }
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
    public Nomencladora getNivelEducacionNomencladora() {
        return nivelEducacionNomencladora;
    }
    public void setNivelEducacionNomencladora(Nomencladora nivelEducacionNomencladora) {
        this.nivelEducacionNomencladora = nivelEducacionNomencladora;
    }
}
