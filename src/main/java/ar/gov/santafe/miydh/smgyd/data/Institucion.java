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
import java.util.Set;


@Entity
public class Institucion {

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
    private Integer institucionId;

    @Column(nullable = false)
    private String nombreInsti;

    @Column
    private String referenteInsti;

    @Column(length = 200)
    private String calle;

    @Column(length = 45)
    private String nro;

    @Column(length = 45)
    private String codArea;

    @Column(length = 45)
    private String telefono;

    @Column(length = 45)
    private String mail;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "localidad_localidad_id", nullable = false)
    private Localidad localidadLocalidad;

    private Nomencladora nomencladoraNomencladora;

    @OneToMany(mappedBy = "institucionInstitucion")
    private Set<Ficha> institucionInstitucionFichas;

    @OneToMany(mappedBy = "institucionInstitucionIdDestino")
    private Set<Derivacion> institucionInstitucionIdDestinoDerivacions;

    public Integer getInstitucionId() {
        return institucionId;
    }

    public void setInstitucionId(final Integer institucionId) {
        this.institucionId = institucionId;
    }

    public String getNombreInsti() {
        return nombreInsti;
    }

    public void setNombreInsti(final String nombreInsti) {
        this.nombreInsti = nombreInsti;
    }

    public String getReferenteInsti() {
        return referenteInsti;
    }

    public void setReferenteInsti(final String referenteInsti) {
        this.referenteInsti = referenteInsti;
    }

    public String getCalle() {
        return calle;
    }

    public void setCalle(final String calle) {
        this.calle = calle;
    }

    public String getNro() {
        return nro;
    }

    public void setNro(final String nro) {
        this.nro = nro;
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

    public String getMail() {
        return mail;
    }

    public void setMail(final String mail) {
        this.mail = mail;
    }

    public Localidad getLocalidadLocalidad() {
        return localidadLocalidad;
    }

    public void setLocalidadLocalidad(final Localidad localidadLocalidad) {
        this.localidadLocalidad = localidadLocalidad;
    }

    public Nomencladora getNomencladoraNomencladora() {
        return nomencladoraNomencladora;
    }

    public void setNomencladoraNomencladora(final Nomencladora nomencladoraNomencladora) {
        this.nomencladoraNomencladora = nomencladoraNomencladora;
    }

    public Set<Ficha> getInstitucionInstitucionFichas() {
        return institucionInstitucionFichas;
    }

    public void setInstitucionInstitucionFichas(final Set<Ficha> institucionInstitucionFichas) {
        this.institucionInstitucionFichas = institucionInstitucionFichas;
    }

    public Set<Derivacion> getInstitucionInstitucionIdDestinoDerivacions() {
        return institucionInstitucionIdDestinoDerivacions;
    }

    public void setInstitucionInstitucionIdDestinoDerivacions(
            final Set<Derivacion> institucionInstitucionIdDestinoDerivacions) {
        this.institucionInstitucionIdDestinoDerivacions = institucionInstitucionIdDestinoDerivacions;
    }

}