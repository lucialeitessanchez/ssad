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
            COALESCE(ng.descripcion, 'Sin especificar'),
            COUNT(DISTINCT p.id)
        )
        FROM Ficha f
        JOIN f.persona p
        JOIN f.fichaBeneficios b
        LEFT JOIN p.generoNomencladora ng
        WHERE b.beneficioSino = 'Otorgado'
        GROUP BY ng.descripcion
        ORDER BY COUNT(DISTINCT p.id) DESC
        """)
    List<IndicadorDTO> beneficiosPorGenero();

        //beneficio por orientacion
        @Query("""
            SELECT new ar.gov.santafe.miydh.smgyd.dto.IndicadorDTO(
                COALESCE(no.descripcion, 'Sin especificar'),
                COUNT(DISTINCT p.id)
            )
            FROM Ficha f
            JOIN f.persona p
            JOIN f.fichaBeneficios b
            LEFT JOIN p.orientacionSexualNomencladora no
            WHERE b.beneficioSino = 'Otorgado'
            GROUP BY no.descripcion
            ORDER BY COUNT(DISTINCT p.id) DESC
            """)
        List<IndicadorDTO> beneficiosPorOrientacion();
        //beneficio por edad
        @Query(value = """
            SELECT 
                CASE 
                    WHEN TIMESTAMPDIFF(YEAR, p.f_nac, CURDATE()) < 18              THEN 'Menor de 18'
                    WHEN TIMESTAMPDIFF(YEAR, p.f_nac, CURDATE()) BETWEEN 18 AND 29 THEN '18-29'
                    WHEN TIMESTAMPDIFF(YEAR, p.f_nac, CURDATE()) BETWEEN 30 AND 44 THEN '30-44'
                    WHEN TIMESTAMPDIFF(YEAR, p.f_nac, CURDATE()) BETWEEN 45 AND 59 THEN '45-59'
                    WHEN TIMESTAMPDIFF(YEAR, p.f_nac, CURDATE()) >= 60             THEN '60 o más'
                    ELSE 'Sin dato'
                END AS rango,
                COUNT(DISTINCT p.id) AS cantidad
            FROM persona p
            INNER JOIN ficha f     ON f.persona_id = p.id
            INNER JOIN beneficio b ON b.ficha_id = f.ficha_id
            WHERE b.beneficio_sino = 'Otorgado'
            GROUP BY rango
            ORDER BY FIELD(rango, 'Menor de 18','18-29','30-44','45-59','60 o más','Sin dato')
            """, nativeQuery = true)
        List<Object[]> beneficiosPorRangoEtario();

        // Total personas con beneficio filtrado por localidad
        @Query("""
            SELECT COUNT(DISTINCT p.id)
            FROM Ficha f
            JOIN f.persona p
            JOIN f.fichaBeneficios b
            WHERE b.beneficioSino = 'Otorgado'
            AND p.localidadReal.localidad = :localidad
            """)
        Long totalConBeneficioPorLocalidad(@Param("localidad") String localidad);
 
// Total beneficios otorgados filtrado por localidad
        @Query("""
            SELECT COUNT(b)
            FROM Beneficio b
            JOIN b.ficha f
            JOIN f.persona p
            WHERE b.beneficioSino = 'Otorgado'
            AND p.localidadReal.localidad = :localidad
            """)
        Long totalBeneficiosOtorgadosPorLocalidad(@Param("localidad") String localidad);
        
// Por tipo de beneficio filtrado por localidad
        @Query("""
            SELECT new ar.gov.santafe.miydh.smgyd.dto.IndicadorDTO(
                b.tipoBeneficioNomencladora.descripcion,
                COUNT(b)
            )
            FROM Beneficio b
            JOIN b.ficha f
            JOIN f.persona p
            WHERE b.beneficioSino = 'Otorgado'
            AND b.tipoBeneficioNomencladora.tipoNomenclador = 'TIPO_BENEFICIO'
            AND p.localidadReal.localidad = :localidad
            GROUP BY b.tipoBeneficioNomencladora.descripcion
            """)
        List<IndicadorDTO> beneficiosPorTipoPorLocalidad(@Param("localidad") String localidad);
 
// Por género filtrado por localidad
        @Query("""
            SELECT new ar.gov.santafe.miydh.smgyd.dto.IndicadorDTO(
                COALESCE(ng.descripcion, 'Sin especificar'),
                COUNT(DISTINCT p.id)
            )
            FROM Ficha f
            JOIN f.persona p
            JOIN f.fichaBeneficios b
            LEFT JOIN p.generoNomencladora ng
            WHERE b.beneficioSino = 'Otorgado'
            AND p.localidadReal.localidad = :localidad
            GROUP BY ng.descripcion
            ORDER BY COUNT(DISTINCT p.id) DESC
            """)
        List<IndicadorDTO> beneficiosPorGeneroPorLocalidad(@Param("localidad") String localidad);
        
// Por orientación filtrado por localidad
        @Query("""
            SELECT new ar.gov.santafe.miydh.smgyd.dto.IndicadorDTO(
                COALESCE(ori.descripcion, 'Sin especificar'),
                COUNT(DISTINCT p.id)
            )
            FROM Ficha f
            JOIN f.persona p
            JOIN f.fichaBeneficios b
            LEFT JOIN p.orientacionSexualNomencladora ori
            WHERE b.beneficioSino = 'Otorgado'
            AND p.localidadReal.localidad = :localidad
            GROUP BY ori.descripcion
            ORDER BY COUNT(DISTINCT p.id) DESC
            """)
        List<IndicadorDTO> beneficiosPorOrientacionPorLocalidad(@Param("localidad") String localidad);
 
// Por rango etario filtrado por localidad
        @Query(value = """
            SELECT
                CASE
                    WHEN TIMESTAMPDIFF(YEAR, p.f_nac, CURDATE()) < 18              THEN 'Menor de 18'
                    WHEN TIMESTAMPDIFF(YEAR, p.f_nac, CURDATE()) BETWEEN 18 AND 29 THEN '18-29'
                    WHEN TIMESTAMPDIFF(YEAR, p.f_nac, CURDATE()) BETWEEN 30 AND 44 THEN '30-44'
                    WHEN TIMESTAMPDIFF(YEAR, p.f_nac, CURDATE()) BETWEEN 45 AND 59 THEN '45-59'
                    WHEN TIMESTAMPDIFF(YEAR, p.f_nac, CURDATE()) >= 60             THEN '60 o más'
                    ELSE 'Sin dato'
                END AS rango,
                COUNT(DISTINCT p.id) AS cantidad
            FROM persona p
            INNER JOIN ficha f     ON f.persona_id = p.id
            INNER JOIN beneficio b ON b.ficha_id = f.ficha_id
            INNER JOIN localidad l ON l.localidad_id = p.localidad_real_id
            WHERE b.beneficio_sino = 'Otorgado'
            AND l.localidad = :localidad
            GROUP BY rango
            ORDER BY FIELD(rango, 'Menor de 18','18-29','30-44','45-59','60 o más','Sin dato')
            """, nativeQuery = true)
        List<Object[]> beneficiosPorRangoEtarioPorLocalidad(@Param("localidad") String localidad);

        }
