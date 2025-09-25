
package ar.gov.santafe.miydh.smgyd.data;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CamposExportables {
    public static final Map<String, Function<Situacion, Object>> CAMPOS = new LinkedHashMap<>();

    static {// 👉 acá vas sumando todos los campos que quieras exponer
        //Datos personales
        CAMPOS.put("departamento", s -> 
        s.getFicha().getPersonaPersona().getLocalidadReal() != null &&
        s.getFicha().getPersonaPersona().getLocalidadReal().getDepartamento() != null
            ? s.getFicha().getPersonaPersona().getLocalidadReal().getDepartamento()
            : "Sin departamento"
        );
    
        CAMPOS.put("localidad", s -> 
            s.getFicha().getPersonaPersona().getLocalidadReal() != null
                ? s.getFicha().getPersonaPersona().getLocalidadReal().getLocalidad()
                : "Sin localidad"
        );
        CAMPOS.put("nroFicha", s -> s.getFicha().getFichaId());
        CAMPOS.put("cambioRegistral", s -> s.getFicha().getPersonaPersona().getCambioRegistral());
        CAMPOS.put("fechaFallecimiento", s -> {
            if (s.getFicha().getPersonaPersona().getFFallec() != null) {
                return s.getFicha().getPersonaPersona().getFFallec().format(
                        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")
                );
            }
            return "";
        });      
        //salud
        CAMPOS.put("obraSocial", s -> {
            if (s.getFicha() != null 
                && s.getFicha().getPrimerSalud() != null
                && s.getFicha().getPrimerSalud().getEfectorObrasocial() != null) {
                return s.getFicha().getPrimerSalud().getEfectorObrasocial() ? "Sí" : "No";
            }
            return "Sin dato";
        });
        CAMPOS.put("cirugiaModifCorp", s -> s.getFicha().getPrimerSalud().getCirugiaModCorporalNomencladora());
        CAMPOS.put("tratHormonizacion", s -> {
            if (s.getFicha() != null 
                && s.getFicha().getPrimerSalud() != null
                && s.getFicha().getPrimerSalud().getTratamientoSiNo() != null) {
                return s.getFicha().getPrimerSalud().getTratamientoSiNo() ? "Sí" : "No";
            }
            return "Sin dato";
        });      
        CAMPOS.put("personaDiscapacidad", s -> {
            if (s.getFicha() != null 
                && s.getFicha().getPrimerSalud() != null
                && s.getFicha().getPrimerSalud().getDiscapacitado() != null) {
                return s.getFicha().getPrimerSalud().getDiscapacitado() ? "Sí" : "No";
            }
            return "Sin dato";
        });    
        CAMPOS.put("atencionSaludMental", s -> {
            if (s.getFicha() != null 
                && s.getFicha().getPrimerSalud() != null
                && s.getFicha().getPrimerSalud().getAtencionSaludMental() != null) {
                return s.getFicha().getPrimerSalud().getAtencionSaludMental() ? "Sí" : "No";
            }
            return "Sin dato";
        });    
        CAMPOS.put("consumoSustancias", s -> {
            if (s.getFicha() != null 
                && s.getFicha().getPrimerSalud() != null
                && s.getFicha().getPrimerSalud().getConsumoSustancias() != null) {
                return s.getFicha().getPrimerSalud().getConsumoSustancias() ? "Sí" : "No";
            }
            return "Sin dato";
        });  
        CAMPOS.put("tratConsumo", s -> {
            if (s.getFicha() != null 
                && s.getFicha().getPrimerSalud() != null
                && s.getFicha().getPrimerSalud().getConsumoTratamiento() != null) {
                return s.getFicha().getPrimerSalud().getConsumoTratamiento() ? "Sí" : "No";
            }
            return "Sin dato";
        });    
        //vivienda
        
        //beneficios
        CAMPOS.put("beneficios", s -> s.getFicha().getfichaBeneficios().stream()
        .map(b -> b.getTipoBeneficioNomencladora() != null ? b.getTipoBeneficioNomencladora().getDescripcion() : "")
        .filter(desc -> !desc.isBlank()) // para evitar strings vacíos
        .collect(Collectors.joining("; ")));

        //educacion
        CAMPOS.put("maxNivelEstudios",s -> s.getFicha().getPrimerEducacion().getMaxNivelEstudiosNomencladora().getDescripcion());
        CAMPOS.put("cursa",s -> s.getFicha().getPrimerEducacion().getCursaActualmente());
        
        //trabajo
        CAMPOS.put("trabajos", s -> s.getFicha().getfichaTrabajoes().stream()
        .map(t -> t.getTipoIngresoNomencladora() != null ? t.getTipoIngresoNomencladora().getDescripcion() : "")
        .filter(desc -> !desc.isBlank()) // para evitar strings vacíos
        .collect(Collectors.joining("; ")));

        //redafectiva
        CAMPOS.put("redAfectiva", s -> s.getFicha().getfichaRedAfectivas().stream()
        .map(a -> a.getRelacion())
        .collect(Collectors.joining("; ")));

        //situaciones
        CAMPOS.put("motivoContacto", s -> s.getMotivoContactoNomencladora().getDescripcion());
        CAMPOS.put("fechaContacto", s -> s.getFechaContacto());
        CAMPOS.put("equipo", s -> s.getEquipo().getNombreEquipo());
    }
}
