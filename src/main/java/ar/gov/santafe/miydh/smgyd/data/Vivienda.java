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


@Entity
public class Vivienda {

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
    private Integer viviendaId;

    @Column
    private Boolean condicionBaO;

    @Column
    private Boolean zonaVivienda;

    @Column
    private Boolean agua;

    @Column
    private String aguaOtro;

    @Column
    private Boolean gas;

    @Column
    private Boolean luz;

    @Column(length = 45)
    private String fechaBaja;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ficha_id")
    private Ficha ficha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "persona_id")
    private Persona personaPersona;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_vivienda_nomencladora_id")
    private Nomencladora tipoViviendaNomencladora;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "condicion_vivienda_nomencladora_id")
    private Nomencladora condicionViviendaNomencladora;

    public Vivienda(Ficha aFicha, Persona personaFicha) {
        this.ficha=aFicha;
        this.personaPersona=personaFicha;
    }

    public Integer getViviendaId() {
        return viviendaId;
    }

    public void setViviendaId(final Integer viviendaId) {
        this.viviendaId = viviendaId;
    }

    public Boolean getCondicionBaO() {
        return condicionBaO;
    }

    public void setCondicionBaO(final Boolean condicionBaO) {
        this.condicionBaO = condicionBaO;
    }

    public Boolean getZonaVivienda() {
        return zonaVivienda;
    }

    public void setZonaVivienda(final Boolean zonaVivienda) {
        this.zonaVivienda = zonaVivienda;
    }

    public Boolean getAgua() {
        return agua;
    }

    public void setAgua(final Boolean agua) {
        this.agua = agua;
    }

    public String getAguaOtro() {
        return aguaOtro;
    }

    public void setAguaOtro(final String aguaOtro) {
        this.aguaOtro = aguaOtro;
    }

    public Boolean getGas() {
        return gas;
    }

    public void setGas(final Boolean gas) {
        this.gas = gas;
    }

    public Boolean getLuz() {
        return luz;
    }

    public void setLuz(final Boolean luz) {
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

}