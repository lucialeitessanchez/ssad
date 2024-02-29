package ar.gov.santafe.miydh.smgyd.data;


import jakarta.persistence.Id;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

@Entity
public class Nomencladora {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String tipoNomenclador;
    private String descripcion;

    public Nomencladora(String aTipoNomenclador, String aDescripcion) {
        this.tipoNomenclador=aTipoNomenclador;
        this.descripcion=aDescripcion;
    }
    public Nomencladora() {
    }
    public long getId() {
        return id;
    }
    public String getTipoNomenclador() {
        return tipoNomenclador;
    }
    public void setTipoNomenclador(String tipoNomenclador) {
        this.tipoNomenclador = tipoNomenclador;
    }
    public String getDescripcion() {
        return descripcion;
    }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
}
