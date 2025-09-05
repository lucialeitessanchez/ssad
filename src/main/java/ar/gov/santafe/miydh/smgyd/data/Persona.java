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
import jakarta.persistence.CascadeType;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Entity
public class Persona{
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
    private String apellido;

    @Column
    private String nombre;

    @Column(length = 45)
    private String cuil;

    @Column(length = 60)
    private String cbu;

    @Column(nullable = false, length = 8)
    private String nrodoc;

    @Column
    private LocalDate fNac;

    @Column
    private LocalDate fFallec;

    @Column
    private Integer edad1erContacto;

    @Column(length = 155)
    private String generoCual;

    @Column(length = 155)
    private String orientacionCual;

    @Column
    private String estadoCivil;

    @Column
    private Boolean pronombre;

    @Column
    private String calleResidencia;

    @Column
    private Integer nroResidencia;

    @Column
    private String calleLegal;

    @Column (length = 45)
    private String deptoInternoLegal;

    @Column (length = 45)
    private String deptoInternoReal;

    @Column
    private Integer nroLegal;

    @Column(length = 45)
    private String codArea;

    @Column(length = 45)
    private String telefono;

    @Column(length = 20)
    private String empresaTelf;

    @Column(length = 45)
    private String codAreaOtro;

    @Column(length = 45)
    private String telefonoOtro;

    @Column(length = 20)
    private String empresaTelfAlt;

    @Column(length = 45)
    private String mail;

    @Column
    private LocalDate fechaBaja;

    @Column
    private Integer hijos;

    @Column
    private Integer cantHijos;

    private Boolean cambioRegistral;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "localidad_real_id")
    private Localidad localidadReal;

    private String localidadDni;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "salud_salud_id")
    private Salud saludSalud;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "orientacion_sexual_nomencladora_id")
    private Nomencladora orientacionSexualNomencladora;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "genero_nomencladora_id")
    private Nomencladora generoNomencladora;

     @OneToMany(mappedBy = "persona", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<MotivoFallecimiento> motivos = new ArrayList<>();


    public Persona(){
        
    }
    public Persona(String aDNI) {
        this.nrodoc=aDNI;
    }
    public String getApellido() {
        return apellido;
    }

    public void setApellido(final String apellido) {
        this.apellido = apellido;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDeptoInternoLegal() {
        return deptoInternoLegal;
    }
    public void setDeptoInternoLegal(String deptoInternoLegal) {
        this.deptoInternoLegal = deptoInternoLegal;
    }
    public String getDeptoInternoReal() {
        return deptoInternoReal;
    }
    public void setDeptoInternoReal(String deptoInternoReal) {
        this.deptoInternoReal = deptoInternoReal;
    }
    public void setNombre(final String nombre) {
        this.nombre = nombre;
    }

    public String getCuil() {
        return cuil;
    }

    public void setCuil(final String cuil) {
        this.cuil = cuil;
    }

    public String getNrodoc() {
        return nrodoc;
    }

    public void setNrodoc(final String nrodoc) {
        this.nrodoc = nrodoc;
    }

    public LocalDate getFNac() {
        return fNac;
    }

    public void setFNac(final LocalDate fNac) {
        this.fNac = fNac;
    }

    public LocalDate getFFallec() {
        return fFallec;
    }

    public void setFFallec(final LocalDate fFallec) {
        this.fFallec = fFallec;
    }

    public Integer getEdad1erContacto() {
        return edad1erContacto;
    }

    public void setEdad1erContacto(final Integer edad1erContacto) {
        this.edad1erContacto = edad1erContacto;
    }

    public String getGeneroCual() {
        return generoCual;
    }

    public void setGeneroCual(final String generoCual) {
        this.generoCual = generoCual;
    }

    public String getOrientacionCual() {
        return orientacionCual;
    }

    public void setOrientacionCual(final String orientacionCual) {
        this.orientacionCual = orientacionCual;
    }

    public String getEstadoCivil() {
        return estadoCivil;
    }

    public void setEstadoCivil(final String estadoCivil) {
        this.estadoCivil = estadoCivil;
    }

    public Boolean getPronombre() {
        return pronombre;
    }

    public void setPronombre(final Boolean pronombre) {
        this.pronombre = pronombre;
    }

    public String getCalleResidencia() {
        return calleResidencia;
    }

    public void setCalleResidencia(final String calleResidencia) {
        this.calleResidencia = calleResidencia;
    }

    public Integer getNroResidencia() {
        return nroResidencia;
    }

    public void setNroResidencia(final Integer nroResidencia) {
        this.nroResidencia = nroResidencia;
    }

    public String getCalleLegal() {
        return calleLegal;
    }

    public void setCalleLegal(final String calleLegal) {
        this.calleLegal = calleLegal;
    }

    public Integer getNroLegal() {
        return nroLegal;
    }

    public void setNroLegal(final Integer nroLegal) {
        this.nroLegal = nroLegal;
    }

    public String getCodArea() {
        return codArea;
    }

    public void setCodArea(final String codArea) {
        this.codArea = codArea;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(final String telefono) {
        this.telefono = telefono;
    }

    public String getCodAreaOtro() {
        return codAreaOtro;
    }

    public void setCodAreaOtro(final String codAreaOtro) {
        this.codAreaOtro = codAreaOtro;
    }

    public String getTelefonoOtro() {
        return telefonoOtro;
    }

    public void setTelefonoOtro(final String telefonoOtro) {
        this.telefonoOtro = telefonoOtro;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(final String mail) {
        this.mail = mail;
    }

    public LocalDate getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(final LocalDate fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public LocalDate getfNac() {
        return fNac;
    }
    public void setfNac(LocalDate fNac) {
        this.fNac = fNac;
    }
    public Boolean getCambioRegistral() {
        return cambioRegistral;
    }
    public void setCambioRegistral(Boolean cambioRegistral) {
        this.cambioRegistral = cambioRegistral;
    }
    public Integer getHijos() {
        return hijos;
    }

    public void setHijos(final Integer hijos) {
        this.hijos = hijos;
    }

    public Integer getCantHijos() {
        return cantHijos;
    }

    public void setCantHijos(final Integer cantHijos) {
        this.cantHijos = cantHijos;
    }

    public Localidad getLocalidadReal() {
        return localidadReal;
    }
    public void setLocalidadReal(Localidad localidadReal) {
        this.localidadReal = localidadReal;
    }
    public String getLocalidadDni() {
        return localidadDni;
    }
    public void setLocalidadDni(String localidadDni) {
        this.localidadDni = localidadDni;
    }
    public Salud getSaludSalud() {
        return saludSalud;
    }

    public void setSaludSalud(final Salud saludSalud) {
        this.saludSalud = saludSalud;
    }

    public Nomencladora getOrientacionSexualNomencladora() {
        return orientacionSexualNomencladora;
    }

    public void setOrientacionSexualNomencladora(final Nomencladora orientacionSexualNomencladora) {
        this.orientacionSexualNomencladora = orientacionSexualNomencladora;
    }

    public Nomencladora getGeneroNomencladora() {
        return generoNomencladora;
    }

    public void setGeneroNomencladora(final Nomencladora generoNomencladora) {
        this.generoNomencladora = generoNomencladora;
    }
    
    public String getEmpresaTelf() {
        return empresaTelf;
    }
    public void setEmpresaTelf(String empresaTelf) {
        this.empresaTelf = empresaTelf;
    }
    public String getEmpresaTelfAlt() {
        return empresaTelfAlt;
    }
    public void setEmpresaTelfAlt(String empresaTelfAlt) {
        this.empresaTelfAlt = empresaTelfAlt;
    }
    public Long getId() {
        return Id;
    }
    public void setId(Long id) {
        Id = id;
    }
    public String getCbu() {
        return cbu;
    }
    public void setCbu(String cbu) {
        this.cbu = cbu;
    }
    // Getters y setters
    public List<MotivoFallecimiento> getMotivos() { return motivos; }
    public void setMotivos(List<MotivoFallecimiento> motivos) { this.motivos = motivos; }

}