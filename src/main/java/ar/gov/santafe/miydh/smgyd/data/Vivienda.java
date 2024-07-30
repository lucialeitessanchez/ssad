package ar.gov.santafe.miydh.smgyd.data;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;


@Entity
public class Vivienda{
@Id
    @Column(nullable = false, updatable = false)
    /*@SequenceGenerator(
            name = "atributos_sequence",
            sequenceName = "atributos_sequence",
            allocationSize = 1,
            initialValue = 100
    )
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "primary_sequence"
    )*/
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long Id;
    @Column
    private String condicionBaO;

    @Column
    private String zonaVivienda;

    @Column
    private String agua;

    @Column
    private String aguaOtro;

    @Column
    private String gas;

    @Column
    private String luz;

    @Column(length = 45)
    private String fechaBaja;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ficha_id")
    private Ficha ficha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "persona_id")
    private Persona personaPersona;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tipo_vivienda_nomencladora_id")
    private Nomencladora tipoViviendaNomencladora;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "condicion_vivienda_nomencladora_id")
    private Nomencladora condicionViviendaNomencladora;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "id_owner")
    private List<ArchivoAdjunto> archivosAdjuntos;

    public Vivienda(Ficha aFicha, Persona personaFicha) {
        this.ficha=aFicha;
        this.personaPersona=personaFicha;
    }

    public Vivienda(){
        
    }

    public String getCondicionBaO() {
        return condicionBaO;
    }

    public void setCondicionBaO(final String condicionBaO) {
        this.condicionBaO = condicionBaO;
    }

    public String getZonaVivienda() {
        return zonaVivienda;
    }

    public void setZonaVivienda(final String zonaVivienda) {
        this.zonaVivienda = zonaVivienda;
    }

    public String getAgua() {
        return agua;
    }

    public void setAgua(final String agua) {
        this.agua = agua;
    }

    public String getAguaOtro() {
        return aguaOtro;
    }

    public void setAguaOtro(final String aguaOtro) {
        this.aguaOtro = aguaOtro;
    }

    public String getGas() {
        return gas;
    }

    public void setGas(final String gas) {
        this.gas = gas;
    }

    public String getLuz() {
        return luz;
    }

    public void setLuz(final String luz) {
        this.luz = luz;
    }

    public String getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(final String fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public Ficha getFicha() {
        return ficha;
    }

    public void setficha(final Ficha ficha) {
        this.ficha = ficha;
    }

    public Persona getPersonaPersona() {
        return personaPersona;
    }

    public void setPersonaPersona(final Persona personaPersona) {
        this.personaPersona = personaPersona;
    }

    public Nomencladora getTipoViviendaNomencladora() {
        return tipoViviendaNomencladora;
    }

    public void setTipoViviendaNomencladora(final Nomencladora tipoViviendaNomencladora) {
        this.tipoViviendaNomencladora = tipoViviendaNomencladora;
    }

    public Nomencladora getCondicionViviendaNomencladora() {
        return condicionViviendaNomencladora;
    }

    public void setCondicionViviendaNomencladora(final Nomencladora condicionViviendaNomencladora) {
        this.condicionViviendaNomencladora = condicionViviendaNomencladora;
    }

    public Long getId() {
        return Id;
    }

    public void setId(Long id) {
        Id = id;
    }

    public void setFicha(Ficha ficha) {
        this.ficha = ficha;
    }

}