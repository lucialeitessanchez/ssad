package ar.gov.santafe.miydh.smgyd.data;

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
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.Set;


@Entity
public class Ficha {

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
    private Integer fichaId;

    @Column
    private LocalDate fechaCreacion;

    @Column
    private LocalDate fechaAlta;

    private LocalDate fechaBaja;

    @Column
    private Integer integranteEquipoPersonaPersonaId;

    @OneToMany(mappedBy = "ficha")
    private Set<Salud> fichaSaluds;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "persona_id")
    private Persona persona;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "equipo_equipo_id")
    private Equipo equipoEquipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "integrante_equipo_integrante_equipo_id")
    private IntegranteEquipo integranteEquipoIntegranteEquipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_ingreso_nomencladora_id")
    private Nomencladora tipoIngresoNomencladora;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_contacto_nomencladora_id")
    private Nomencladora tipoContactoNomencladora;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "condicion_vida_nomencladora_id")
    private Nomencladora condicionVidaNomencladora;

    @OneToMany(mappedBy = "ficha")
    private Set<PersonaConviviente> fichaPersonaConvivientes;

    @OneToMany(mappedBy = "ficha")
    private Set<RedAfectiva> fichaRedAfectivas;

    @OneToMany(mappedBy = "ficha")
    private Set<Educacion> fichaEducacions;

    @OneToMany(mappedBy = "ficha")
    private Set<Trabajo> fichaTrabajoes;

    @OneToMany(mappedBy = "ficha")
    private Set<Vivienda> fichaViviendas;

    @OneToMany(mappedBy = "ficha")
    private Set<Beneficio> fichaBeneficios;

    @OneToMany(mappedBy = "ficha")
    private Set<Situacion> fichaSituacions;

    public Ficha( ){

    }

    public Integer getFichaId() {
        return fichaId;
    }

    public void setFichaId(final Integer fichaId) {
        this.fichaId = fichaId;
    }

    public LocalDate getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(final LocalDate fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDate getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(final LocalDate fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public LocalDate getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(final LocalDate fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public Integer getIntegranteEquipoPersonaPersonaId() {
        return integranteEquipoPersonaPersonaId;
    }

    public void setIntegranteEquipoPersonaPersonaId(
            final Integer integranteEquipoPersonaPersonaId) {
        this.integranteEquipoPersonaPersonaId = integranteEquipoPersonaPersonaId;
    }

    public Set<Salud> getfichaSaluds() {
        return fichaSaluds;
    }

    public void setfichaSaluds(final Set<Salud> fichaSaluds) {
        this.fichaSaluds = fichaSaluds;
    }

    public void setPersona(Persona aPersona){
        this.persona=aPersona;
    }

    public Persona getPersonaPersona() {
        return persona;
    }
    
    public Equipo getEquipoEquipo() {
        return equipoEquipo;
    }

    public void setEquipoEquipo(final Equipo equipoEquipo) {
        this.equipoEquipo = equipoEquipo;
    }

    public IntegranteEquipo getIntegranteEquipoIntegranteEquipo() {
        return integranteEquipoIntegranteEquipo;
    }

    public void setIntegranteEquipoIntegranteEquipo(
            final IntegranteEquipo integranteEquipoIntegranteEquipo) {
        this.integranteEquipoIntegranteEquipo = integranteEquipoIntegranteEquipo;
    }

    public Nomencladora getTipoIngresoNomencladora() {
        return tipoIngresoNomencladora;
    }

    public void setTipoIngresoNomencladora(final Nomencladora tipoIngresoNomencladora) {
        this.tipoIngresoNomencladora = tipoIngresoNomencladora;
    }

    public Nomencladora getTipoContactoNomencladora() {
        return tipoContactoNomencladora;
    }

    public void setTipoContactoNomencladora(final Nomencladora tipoContactoNomencladora) {
        this.tipoContactoNomencladora = tipoContactoNomencladora;
    }

    public Set<PersonaConviviente> getfichaPersonaConvivientes() {
        return fichaPersonaConvivientes;
    }

    public void setfichaPersonaConvivientes(
            final Set<PersonaConviviente> fichaPersonaConvivientes) {
        this.fichaPersonaConvivientes = fichaPersonaConvivientes;
    }

    public Set<RedAfectiva> getfichaRedAfectivas() {
        return fichaRedAfectivas;
    }

    public void setfichaRedAfectivas(final Set<RedAfectiva> fichaRedAfectivas) {
        this.fichaRedAfectivas = fichaRedAfectivas;
    }

    public Set<Educacion> getfichaEducacions() {
        return fichaEducacions;
    }

    public void setfichaEducacions(final Set<Educacion> fichaEducacions) {
        this.fichaEducacions = fichaEducacions;
    }

    public Set<Trabajo> getfichaTrabajoes() {
        return fichaTrabajoes;
    }

    public void setfichaTrabajoes(final Set<Trabajo> fichaTrabajoes) {
        this.fichaTrabajoes = fichaTrabajoes;
    }

    public Set<Vivienda> getFichaViviendas() {
        return fichaViviendas;
    }

    public void setFichaViviendas(final Set<Vivienda> fichaViviendas) {
        this.fichaViviendas = fichaViviendas;
    }

    public Set<Beneficio> getfichaBeneficios() {
        return fichaBeneficios;
    }

    public void setfichaBeneficios(final Set<Beneficio> fichaBeneficios) {
        this.fichaBeneficios = fichaBeneficios;
    }

    public Set<Situacion> getfichaSituacions() {
        return fichaSituacions;
    }

    public void setfichaSituacions(final Set<Situacion> fichaSituacions) {
        this.fichaSituacions = fichaSituacions;
    }

    //getter conveniencia para exportar
    public Salud getPrimerSalud() {
        if (fichaSaluds != null && !fichaSaluds.isEmpty()) {
            return fichaSaluds.iterator().next();
        }
        return null;
    }

    // Getter conveniencia para exportar o usar como campo único
    public Vivienda getPrimerVivienda() {
        if (fichaViviendas != null && !fichaViviendas.isEmpty()) {
            return fichaViviendas.iterator().next();
        }
        return null;
    }

 // Getter conveniencia para exportar o usar como campo único
    public Educacion getPrimerEducacion() {
        if (fichaEducacions != null && !fichaEducacions.isEmpty()) {
            return fichaEducacions.iterator().next();
        }
        return null;
    }

//getter conveniencia para exportar
public Beneficio getPrimerBeneficio() {
    if (fichaBeneficios!= null && !fichaBeneficios.isEmpty()) {
        return fichaBeneficios.iterator().next();
    }
    return null;
}


}