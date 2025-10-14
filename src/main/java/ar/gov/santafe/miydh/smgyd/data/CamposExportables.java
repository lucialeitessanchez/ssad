
package ar.gov.santafe.miydh.smgyd.data;

import java.time.LocalDate;
import java.time.Period;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CamposExportables {
    public static final Map<String, Function<Situacion, Object>> CAMPOS = new LinkedHashMap<>();

    static {// 👉 acá vas sumando todos los campos que quieras exponer
        //Datos personales
        CAMPOS.put("departamento", s -> 
        s.getFicha().getPersonaPersona().getLocalidadReal() != null 
        && s.getFicha().getPersonaPersona().getFechaBaja() !=null &&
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
        CAMPOS.put("genero", s -> s.getFicha().getPersonaPersona().getGeneroNomencladora().getDescripcion());
        CAMPOS.put("orientacionSexual", s -> s.getFicha().getPersonaPersona().getOrientacionSexualNomencladora().getDescripcion());
        //CAMPOS.put("cambioRegistral", s -> s.getFicha().getPersonaPersona().getCambioRegistral());
        CAMPOS.put("cambioRegistral", s -> {
            if (s.getFicha() != null 
                && s.getFicha().getPersonaPersona().getCambioRegistral() != null) {
                return s.getFicha().getPersonaPersona().getCambioRegistral()? "Sí" : "No";
            }
            return "Sin dato";
        });  
        CAMPOS.put("estadoCivil", s -> s.getFicha().getPersonaPersona().getEstadoCivil());
        CAMPOS.put("fNac", s -> {
            if (s.getFicha().getPersonaPersona().getFNac() != null) {
                return s.getFicha().getPersonaPersona().getFNac().format(
                        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")
                );
            }
            return "";            
        });     
        CAMPOS.put("edad", s -> {
            LocalDate fechaNacimiento = s.getFicha().getPersonaPersona().getFNac();
            if (fechaNacimiento == null) {
                return "Sin dato";
            }
            return String.valueOf(Period.between(fechaNacimiento, LocalDate.now()).getYears());
        });
        CAMPOS.put("fechaFallecimiento", s -> {
            if (s.getFicha().getPersonaPersona().getFFallec() != null) {
                return s.getFicha().getPersonaPersona().getFFallec().format(
                        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")
                );
            }
            return "";            
        });      
        CAMPOS.put("bajaPersona", s -> {
            var fecha = s.getFicha().getPersonaPersona().getFechaBaja();
         //   if (fecha == null) return "Sin dato";
        
            return fecha.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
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
        CAMPOS.put("cualTratHormonizacion", s -> s.getFicha().getPrimerSalud().getTratCual());
        CAMPOS.put("personaDiscapacidad", s -> {
            if (s.getFicha() != null 
                && s.getFicha().getPrimerSalud() != null
                && s.getFicha().getPrimerSalud().getDiscapacitado() != null) {
                return s.getFicha().getPrimerSalud().getDiscapacitado() ? "Sí" : "No";
            }
            return "Sin dato";
        });    
        CAMPOS.put("cualDiscapacidad", s -> s.getFicha().getPrimerSalud().getDiscapacidadCual());
        CAMPOS.put("tieneCud", s -> s.getFicha().getPrimerSalud().getCertificadoCud());
        CAMPOS.put("tieneCud", s -> {
            if (s.getFicha() != null 
                && s.getFicha().getPrimerSalud() != null
                && s.getFicha().getPrimerSalud().getCertificadoCud() != null) {
                return s.getFicha().getPrimerSalud().getCertificadoCud() ? "Sí" : "No";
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
        CAMPOS.put("tipoVivienda",s -> s.getFicha().getPrimerVivienda().getTipoViviendaNomencladora().getDescripcion());
        CAMPOS.put("zonaVivienda",s -> s.getFicha().getPrimerVivienda().getZonaVivienda());
        CAMPOS.put("condicionVivienda",s -> s.getFicha().getPrimerVivienda().getCondicionViviendaNomencladora().getDescripcion());
        CAMPOS.put("condicionBanio",s -> s.getFicha().getPrimerVivienda().getCondicionBaO());
        CAMPOS.put("agua",s -> s.getFicha().getPrimerVivienda().getAgua());
        CAMPOS.put("gas",s -> s.getFicha().getPrimerVivienda().getGas());
        CAMPOS.put("luz",s -> s.getFicha().getPrimerVivienda().getLuz());
        
        // Beneficios
        CAMPOS.put("beneficios", s -> {
                if (s.getFicha() != null && s.getFicha().getfichaBeneficios() != null) {
                    return s.getFicha().getfichaBeneficios().stream()
                            .map(b  ->{
                                String tipo = (b.getTipoBeneficioNomencladora() != null)
                                        ? b.getTipoBeneficioNomencladora().getDescripcion()
                                        : "Sin tipo";
                                String sino = (b.getBeneficioSino() != null)
                                        ? b.getBeneficioSino()
                                        : "Sin dato";
                                String fecha = (b.getFechaInicioCobro() != null)
                                        ? b.getFechaInicioCobro().toString()
                                        : "Sin fecha";
                                // Ejemplo de formato: "TUC (Sí - 2024-05-10)"
                                return tipo + " (" + sino + " - " + fecha + ")";
                            })
                            .filter(desc -> !desc.isBlank())
                            .collect(Collectors.toCollection(LinkedHashSet::new)) // <-- elimina duplicados manteniendo orden
                            .stream()
                            .collect(Collectors.joining("- "));
                }
                return "Sin dato";
        });
      
           //educacion
     //   CAMPOS.put("maxNivelEstudios",s -> s.getFicha().getPrimerEducacion().getMaxNivelEstudiosNomencladora().getDescripcion());
        CAMPOS.put("nivelEstudios", s -> {
            Educacion edu = s.getFicha().getPrimerEducacion();
            if (edu != null && edu.getNivelEstudiosNomencladora() != null) {
                return edu.getNivelEstudiosNomencladora().getDescripcion();
            }
            return ""; // vacío si no hay datos
        }); 
        CAMPOS.put("maxNivelEstudios", s -> {
            Educacion edu = s.getFicha().getPrimerEducacion();
            if (edu != null && edu.getMaxNivelEstudiosNomencladora() != null) {
                return edu.getMaxNivelEstudiosNomencladora().getDescripcion();
            }
            return ""; // vacío si no hay datos
        }); 
        CAMPOS.put("tallerCapacitacion",s->s.getFicha().getPrimerEducacion().getTallerCual());
        CAMPOS.put("cursa",s -> s.getFicha().getPrimerEducacion().getCursaActualmente());
        CAMPOS.put("cursa", s -> {
            if (s.getFicha() != null 
                && s.getFicha().getPrimerEducacion() != null
                && s.getFicha().getPrimerEducacion().getCursaActualmente() != null) {
                return s.getFicha().getPrimerEducacion().getCursaActualmente() ? "Sí" : "No";
            }
            return "Sin dato";
        });    
      // Trabajos
        CAMPOS.put("trabajos", s -> {
            if (s.getFicha() != null && s.getFicha().getfichaTrabajoes() != null) {
                return s.getFicha().getfichaTrabajoes().stream()
                        .map(b -> b.getTipoIngresoNomencladora() != null
                                ? b.getTipoIngresoNomencladora().getDescripcion()
                                : "Sin tipo")
                        .filter(desc -> !desc.isBlank())
                        .collect(Collectors.toCollection(LinkedHashSet::new)) // <-- elimina duplicados manteniendo orden
                        .stream()
                        .collect(Collectors.joining("- "));
            }
            return "Sin dato";
        });

        //redafectiva
        CAMPOS.put("redAfectiva", s -> {
            try {
                if (s.getFicha() == null) return "Sin dato";
                var reds = s.getFicha().getfichaRedAfectivas();
                if (reds == null || reds.isEmpty()) return "Sin dato";
        
                return reds.stream()
                        .map(r -> r != null && r.getRelacion() != null ? r.getRelacion().trim() : "Sin tipo")
                        .filter(desc -> !desc.isBlank())
                        .distinct()
                        .collect(Collectors.joining("- "));
        
            } catch (org.hibernate.LazyInitializationException e) {
                return "Sin dato"; // o "No cargado"
            }
        });
     /*   CAMPOS.put("redAfectiva", s -> {
            if (s.getFicha() == null) {
                return "Sin dato";
            }
            var reds = s.getFicha().getfichaRedAfectivas();
            if (reds == null || reds.isEmpty()) {
                return "Sin dato";
            }
        
            return reds.stream()
                    .map(r -> r != null && r.getRelacion() != null ? r.getRelacion().trim() : "Sin tipo")
                    .filter(desc -> !desc.isBlank())
                    .collect(Collectors.joining("- "));
        });*/
        //situaciones
        CAMPOS.put("motivoContacto", s -> s.getMotivoContactoNomencladora().getDescripcion());
        CAMPOS.put("fechaContacto", s -> s.getFechaContacto());
        CAMPOS.put("equipo", s -> s.getEquipo().getNombreEquipo());
    }
}
