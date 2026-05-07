package ar.gov.santafe.miydh.smgyd.data;

import org.antlr.v4.runtime.atn.SemanticContext.AND;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ar.gov.santafe.miydh.smgyd.dto.IndicadorDTO;

import java.util.List;


public interface FichaRepository extends JpaRepository<Ficha, Long>, JpaSpecificationExecutor<Ficha> {
    @Query("SELECT f FROM Ficha f JOIN f.persona p WHERE p.nrodoc LIKE %:nrodoc%")
    List<Ficha> findByNroDocContaining(@Param("nrodoc") String nrodoc);

    @Query("SELECT f FROM Ficha f JOIN f.persona p WHERE p.nrodoc LIKE %:nrodoc% AND f.equipoEquipo =:equipoEquipo")
    List<Ficha> findByNroDocContainingAndEquipoEquipo(@Param("nrodoc") String nrodoc,@Param("equipoEquipo") Equipo equipo);


    @Query("SELECT f FROM Ficha f JOIN f.persona p WHERE p.apellido LIKE %:apellido%")
    List<Ficha> findByApellidoContaining(@Param("apellido") String apellido);

    @Query("SELECT f FROM Ficha f JOIN f.persona p WHERE p.apellido LIKE %:apellido% AND f.equipoEquipo =:equipoEquipo")
    List<Ficha> findByApellidoContainingAndEquipoEquipo(@Param("apellido") String apellido,@Param("equipoEquipo") Equipo equipo);
   
    List<Ficha> findByFichaIdAndEquipoEquipo(int fichaId,Equipo equipoEquipo);

    Ficha findByPersona(Persona persona);

    @Query("""
    SELECT COUNT(f)
    FROM Ficha f
    WHERE f.fechaBaja IS NULL
    """)
    Long contarFichasActivas();

    @Query("""
    SELECT COUNT(DISTINCT f.persona.id)
    FROM Ficha f
    WHERE f.fechaBaja IS NULL
    """)
    Long contarPersonasConFichaActiva();

    //cantidad por genero
    @Query("""
    SELECT new ar.gov.santafe.miydh.smgyd.dto.IndicadorDTO(
        g.descripcion,
        COUNT(f)
    )
        FROM Ficha f
        JOIN f.persona p
        JOIN p.generoNomencladora g
        WHERE f.fechaBaja IS NULL
        GROUP BY g.descripcion
        """)
        List<IndicadorDTO> cantidadPorGenero();
    //por orientacion sexual
        @Query("""
        SELECT new ar.gov.santafe.miydh.smgyd.dto.IndicadorDTO(
            o.descripcion,
            COUNT(f)
        )
        FROM Ficha f
        JOIN f.persona p
        JOIN p.orientacionSexualNomencladora o
        WHERE f.fechaBaja IS NULL
        GROUP BY o.descripcion
        """)
        List<IndicadorDTO> cantidadPorOrientacion();

        //por localidad
        @Query("""
            SELECT new ar.gov.santafe.miydh.smgyd.dto.IndicadorDTO(
                l.localidad,
                COUNT(f)
            )
            FROM Ficha f
            JOIN f.persona p
            JOIN p.localidadReal l
            WHERE f.fechaBaja IS NULL
            GROUP BY l.localidad
            """)
            List<IndicadorDTO> cantidadPorLocalidad();

        //cant por departamento
        @Query("""
        SELECT new ar.gov.santafe.miydh.smgyd.dto.IndicadorDTO(
            l.departamento,
            COUNT(f)
        )
        FROM Ficha f
        JOIN f.persona p
        JOIN p.localidadReal l
        WHERE f.fechaBaja IS NULL
        GROUP BY l.departamento
        """)
        List<IndicadorDTO> cantidadPorDepartamento();

        //total con beneficio
        @Query("""
            SELECT COUNT(DISTINCT f)
            FROM Ficha f
            JOIN f.fichaBeneficios b
            """)
            Long totalConBeneficio();

        //por tipo de beneficio - solo otorgados agrupa por descripcion
        @Query("""
        SELECT new ar.gov.santafe.miydh.smgyd.dto.IndicadorDTO(
            b.tipoBeneficioNomencladora.descripcion,
            COUNT(b)
        )
        FROM Beneficio b
        WHERE b.beneficioSino = 'Otorgado'
        AND b.tipoBeneficioNomencladora.tipoNomenclador = 'TIPO_BENEFICIO'
        GROUP BY b.tipoBeneficioNomencladora.descripcion
        """)
        List<IndicadorDTO> beneficiosPorTipo();

        //total con beneficio otorgado
        @Query("""
        SELECT COUNT(b)
        FROM Beneficio b
        WHERE b.beneficioSino = 'Otorgado'
        """)
        Long totalBeneficiosOtorgados();

        //beneficio por genero
        @Query("""
        SELECT new ar.gov.santafe.miydh.smgyd.dto.IndicadorDTO(
            g.descripcion,
            COUNT(b)
        )
        FROM Beneficio b
        JOIN b.personaPersona p
        JOIN p.generoNomencladora g
        WHERE b.beneficioSino = 'Otorgado'
        GROUP BY g.descripcion
        """)
        List<IndicadorDTO> beneficiosPorGenero();

        //beneficio por orientacion
        @Query("""
            SELECT new ar.gov.santafe.miydh.smgyd.dto.IndicadorDTO(
                o.descripcion,
                COUNT(b)
            )
            FROM Beneficio b
            JOIN b.personaPersona p
            JOIN p.orientacionSexualNomencladora o
            WHERE b.beneficioSino = 'Otorgado'
            GROUP BY o.descripcion
            """)
            List<IndicadorDTO> beneficiosPorOrientacion();

        //beneficio por edad
        @Query("""
    SELECT new ar.gov.santafe.miydh.smgyd.dto.IndicadorDTO(
            CASE 
                WHEN FUNCTION('TIMESTAMPDIFF', YEAR, p.fNac, CURRENT_DATE) < 18 THEN '0-17'
                WHEN FUNCTION('TIMESTAMPDIFF', YEAR, p.fNac, CURRENT_DATE) BETWEEN 18 AND 29 THEN '18-29'
                WHEN FUNCTION('TIMESTAMPDIFF', YEAR, p.fNac, CURRENT_DATE) BETWEEN 30 AND 59 THEN '30-59'
                ELSE '60+'
            END,
            COUNT(b)
        )
        FROM Beneficio b
        JOIN b.personaPersona p
        WHERE b.beneficioSino = 'Otorgado'
        AND p.fNac IS NOT NULL
        GROUP BY 
            CASE 
                WHEN FUNCTION('TIMESTAMPDIFF', YEAR, p.fNac, CURRENT_DATE) < 18 THEN '0-17'
                WHEN FUNCTION('TIMESTAMPDIFF', YEAR, p.fNac, CURRENT_DATE) BETWEEN 18 AND 29 THEN '18-29'
                WHEN FUNCTION('TIMESTAMPDIFF', YEAR, p.fNac, CURRENT_DATE) BETWEEN 30 AND 59 THEN '30-59'
                ELSE '60+'
            END
    """)
    List<IndicadorDTO> beneficiosPorRangoEtario();

}
