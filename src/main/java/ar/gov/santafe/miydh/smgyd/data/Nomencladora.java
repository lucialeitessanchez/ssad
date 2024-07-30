package ar.gov.santafe.miydh.smgyd.data;


import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;



@Entity
public class Nomencladora implements Serializable {

    @Id
    //@GeneratedValue(strategy = GenerationType.SEQUENCE)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(nullable = false, updatable = false)
    private Integer nomencladoraId;

    @Column(nullable = false, length = 45)
    private String tipoNomenclador;

    @Column
    private String descripcion;
    
    public Nomencladora() {
    }
    
    public Nomencladora(String tipoNomenclador, String descripcion) {
        this.tipoNomenclador = tipoNomenclador;
        this.descripcion = descripcion;
    }

    public Integer getNomencladoraId() {
        return nomencladoraId;
    }

    public String getTipoNomenclador() {
        return tipoNomenclador;
    }

    public void setTipoNomenclador(final String tipoNomenclador) {
        this.tipoNomenclador = tipoNomenclador;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(final String descripcion) {
        this.descripcion = descripcion;
    }
    
}