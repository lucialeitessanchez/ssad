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
import java.util.Set;


@Entity
public class Ficha {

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
    private Integer fichaId;

    @Column(nullable = false)
    private LocalDate fechaCreacion;

    @Column(nullable = false)
    private LocalDate fechaAlta;

    private LocalDate fechaBaja;

    @Column(nullable = false)
    private Integer integranteEquipoPersonaPersonaId;

    @OneToMany(mappedBy = "fichaFicha")
    private Set<Salud> fichaFichaSaluds;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "condicion_vida_condicion_vida_id", nullable = false)
    private CondicionVida condicionVidaCondicionVida;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "institucion_institucion_id")
    private Institucion institucionInstitucion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "persona_persona_id", nullable = false)
    private Persona personaPersona;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipo_equipo_id", nullable = false)
    private Equipo equipoEquipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "integrante_equipo_integrante_equipo_id", nullable = false)
    private IntegranteEquipo integranteEquipoIntegranteEquipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nomencladora_id", insertable = false, updatable = false)
    private Nomencladora tipoIngresoNomencladora;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nomencladora_id", insertable = false, updatable = false)
    private Nomencladora tipoContactoNomencladora;

    @OneToMany(mappedBy = "fichaFicha")
    private Set<PersonaConviviente> fichaFichaPersonaConvivientes;

    @OneToMany(mappedBy = "fichaFicha")
    private Set<RedAfectiva> fichaFichaRedAfectivas;

    @OneToMany(mappedBy = "fichaFicha")
    private Set<Educacion> fichaFichaEducacions;

    @OneToMany(mappedBy = "fichaFicha")
    private Set<Trabajo> fichaFichaTrabajoes;

    @OneToMany(mappedBy = "fichaFicha")
    private Set<Vivienda> fichaFichaViviendas;

    @OneToMany(mappedBy = "fichaFicha")
    private Set<Beneficio> fichaFichaBeneficios;

    @OneToMany(mappedBy = "fichaFicha")
    private Set<Situacion> fichaFichaSituacions;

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

    public Set<Salud> getFichaFichaSaluds() {
        return fichaFichaSaluds;
    }

    public void setFichaFichaSaluds(final Set<Salud> fichaFichaSaluds) {
        this.fichaFichaSaluds = fichaFichaSaluds;
    }

    public CondicionVida getCondicionVidaCondicionVida() {
        return condicionVidaCondicionVida;
    }

    public void setCondicionVidaCondicionVida(final CondicionVida condicionVidaCondicionVida) {
        this.condicionVidaCondicionVida = condicionVidaCondicionVida;
    }

    public Institucion getInstitucionInstitucion() {
        return institucionInstitucion;
    }

    public void setInstitucionInstitucion(final Institucion institucionInstitucion) {
        this.institucionInstitucion = institucionInstitucion;
    }

    public Persona getPersonaPersona() {
        return personaPersona;
    }

    public void setPersonaPersona(final Persona personaPersona) {
        this.personaPersona = personaPersona;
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

    public Set<PersonaConviviente> getFichaFichaPersonaConvivientes() {
        return fichaFichaPersonaConvivientes;
    }

    public void setFichaFichaPersonaConvivientes(
            final Set<PersonaConviviente> fichaFichaPersonaConvivientes) {
        this.fichaFichaPersonaConvivientes = fichaFichaPersonaConvivientes;
    }

    public Set<RedAfectiva> getFichaFichaRedAfectivas() {
        return fichaFichaRedAfectivas;
    }

    public void setFichaFichaRedAfectivas(final Set<RedAfectiva> fichaFichaRedAfectivas) {
        this.fichaFichaRedAfectivas = fichaFichaRedAfectivas;
    }

    public Set<Educacion> getFichaFichaEducacions() {
        return fichaFichaEducacions;
    }

    public void setFichaFichaEducacions(final Set<Educacion> fichaFichaEducacions) {
        this.fichaFichaEducacions = fichaFichaEducacions;
    }

    public Set<Trabajo> getFichaFichaTrabajoes() {
        return fichaFichaTrabajoes;
    }

    public void setFichaFichaTrabajoes(final Set<Trabajo> fichaFichaTrabajoes) {
        this.fichaFichaTrabajoes = fichaFichaTrabajoes;
    }

    public Set<Vivienda> getFichaFichaViviendas() {
        return fichaFichaViviendas;
    }

    public void setFichaFichaViviendas(final Set<Vivienda> fichaFichaViviendas) {
        this.fichaFichaViviendas = fichaFichaViviendas;
    }

    public Set<Beneficio> getFichaFichaBeneficios() {
        return fichaFichaBeneficios;
    }

    public void setFichaFichaBeneficios(final Set<Beneficio> fichaFichaBeneficios) {
        this.fichaFichaBeneficios = fichaFichaBeneficios;
    }

    public Set<Situacion> getFichaFichaSituacions() {
        return fichaFichaSituacions;
    }

    public void setFichaFichaSituacions(final Set<Situacion> fichaFichaSituacions) {
        this.fichaFichaSituacions = fichaFichaSituacions;
    }

}