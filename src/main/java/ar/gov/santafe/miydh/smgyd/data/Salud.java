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
import java.util.Set;


@Entity
public class Salud{
    @Id
    @Column(nullable = false, updatable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long Id;
    @Column
    private Boolean efectorObrasocial;

    @Column
    private String cual;

    @Column
    private String cualEfector;

    @Column
    private String causaAsistencia;

    @Column
    private String profesionalReferencia;

    @Column
    private Boolean controlMedico;

    @Column
    private Boolean otrosTrat;

    @Column
    private String tratCual;

    @Column
    private Boolean tratamientoSiNo;

    @Column
    private String medicoCabecera;

    @Column
    private Boolean discapacitado;

    @Column
    private String discapacidadCual;

    @Column
    private Boolean certificadoCud;

    @Column
    private String nroCud;

    @Column
    private String obsDiscapacidad;

    @Column
    private Boolean atencionSaludMental;

    @Column
    private String profesionalSaludMental;

    @Column
    private Boolean consumoSustancias;

    @Column
    private Boolean consumoTratamiento;

    @Column
    private String obsConsumo;

    @Column
    private String observaciones;

    @Column
    private LocalDate fechaBaja;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ficha_id")
    private Ficha ficha;

    private Nomencladora cirugiaModCorporalNomencladora;

    @OneToMany(mappedBy = "saludSalud")
    private Set<Persona> saludSaludPersonae;
    public Salud(){

    }

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tratHormonizacion_nomencladora_id")
    private Nomencladora tratHormonizacionNomencladora;

    public Salud(Ficha aFicha) {
        this.ficha=aFicha;
    }

    public Boolean getEfectorObrasocial() {
        return efectorObrasocial;
    }

    public void setEfectorObrasocial(final Boolean efectorObrasocial) {
        this.efectorObrasocial = efectorObrasocial;
    }

    public Boolean getTratamientoSiNo() {
        return tratamientoSiNo;
    }

    public void setTratamientoSiNo(final Boolean tratamientoSiNo) {
        this.tratamientoSiNo = tratamientoSiNo;
    }

    public String getCual() {
        return cual;
    }

    public void setCual(final String cual) {
        this.cual = cual;
    }

    public String getCualEfector() {
        return cualEfector;
    }
    public void setCualEfector(final String cualEfector) {
        this.cualEfector = cualEfector;
    }
    

    public String getCausaAsistencia() {
        return causaAsistencia;
    }

    public void setCausaAsistencia(final String causaAsistencia) {
        this.causaAsistencia = causaAsistencia;
    }

    public String getProfesionalReferencia() {
        return profesionalReferencia;
    }

    public void setProfesionalReferencia(final String profesionalReferencia) {
        this.profesionalReferencia = profesionalReferencia;
    }

    public Nomencladora getTratHormonizacionNomencladora() {
        return tratHormonizacionNomencladora;
    }
    public void setTratHormonizacionNomencladora(final Nomencladora tratHormonizacionNomencladora) {
        this.tratHormonizacionNomencladora = tratHormonizacionNomencladora;
    }

    public Boolean getControlMedico() {
        return controlMedico;
    }

    public void setControlMedico(final Boolean controlMedico) {
        this.controlMedico = controlMedico;
    }

    public Boolean getOtrosTrat() {
        return otrosTrat;
    }

    public void setOtrosTrat(final Boolean otrosTrat) {
        this.otrosTrat = otrosTrat;
    }

    public String getTratCual() {
        return tratCual;
    }

    public void setTratCual(final String tratCual) {
        this.tratCual = tratCual;
    }

    public String getMedicoCabecera() {
        return medicoCabecera;
    }

    public void setMedicoCabecera(final String medicoCabecera) {
        this.medicoCabecera = medicoCabecera;
    }

    public Boolean getDiscapacitado() {
        return discapacitado;
    }

    public void setDiscapacitado(final Boolean discapacitado) {
        this.discapacitado = discapacitado;
    }

    public String getDiscapacidadCual() {
        return discapacidadCual;
    }

    public void setDiscapacidadCual(final String discapacidadCual) {
        this.discapacidadCual = discapacidadCual;
    }

    public Boolean getCertificadoCud() {
        return certificadoCud;
    }

    public void setCertificadoCud(final Boolean certificadoCud) {
        this.certificadoCud = certificadoCud;
    }

    public String getNroCud() {
        return nroCud;
    }

    public void setNroCud(final String nroCud) {
        this.nroCud = nroCud;
    }

    public String getObsDiscapacidad() {
        return obsDiscapacidad;
    }

    public void setObsDiscapacidad(final String obsDiscapacidad) {
        this.obsDiscapacidad = obsDiscapacidad;
    }

    public Boolean getAtencionSaludMental() {
        return atencionSaludMental;
    }

    public void setAtencionSaludMental(final Boolean atencionSaludMental) {
        this.atencionSaludMental = atencionSaludMental;
    }

    public String getProfesionalSaludMental() {
        return profesionalSaludMental;
    }

    public void setProfesionalSaludMental(final String profesionalSaludMental) {
        this.profesionalSaludMental = profesionalSaludMental;
    }

    public Boolean getConsumoSustancias() {
        return consumoSustancias;
    }

    public void setConsumoSustancias(final Boolean consumoSustancias) {
        this.consumoSustancias = consumoSustancias;
    }

    public Boolean getConsumoTratamiento() {
        return consumoTratamiento;
    }

    public void setConsumoTratamiento(final Boolean consumoTratamiento) {
        this.consumoTratamiento = consumoTratamiento;
    }

    public String getObsConsumo() {
        return obsConsumo;
    }

    public void setObsConsumo(final String obsConsumo) {
        this.obsConsumo = obsConsumo;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(final String observaciones) {
        this.observaciones = observaciones;
    }

    public LocalDate getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(final LocalDate fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public Ficha getFicha() {
        return ficha;
    }

    public void setFicha(final Ficha ficha) {
        this.ficha = ficha;
    }

    public Nomencladora getCirugiaModCorporalNomencladora() {
        return cirugiaModCorporalNomencladora;
    }

    public void setCirugiaModCorporalNomencladora(
            final Nomencladora cirugiaModCorporalNomencladora) {
        this.cirugiaModCorporalNomencladora = cirugiaModCorporalNomencladora;
    }

    public Set<Persona> getSaludSaludPersonae() {
        return saludSaludPersonae;
    }

    public void setSaludSaludPersonae(final Set<Persona> saludSaludPersonae) {
        this.saludSaludPersonae = saludSaludPersonae;
    }

    public Long getId() {
        return Id;
    }

    public void setId(Long id) {
        Id = id;
    }

}