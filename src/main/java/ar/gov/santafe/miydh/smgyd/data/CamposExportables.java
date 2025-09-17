
package ar.gov.santafe.miydh.smgyd.data;

import java.util.*;
import java.util.function.Function;

public class CamposExportables {
    public static final Map<String, Function<Situacion, Object>> CAMPOS = new LinkedHashMap<>();

    static {
        CAMPOS.put("ID Situación", s -> s.getSituacionId());
        CAMPOS.put("Nro ficha", s -> s.getFicha().getFichaId());
        CAMPOS.put("Apellido", s -> s.getFicha().getPersonaPersona().getApellido());
        CAMPOS.put("Apellido", s -> s.getFicha().getPersonaPersona().getNombre());
        CAMPOS.put("Documento", s -> s.getFicha().getPersonaPersona().getNrodoc());
        CAMPOS.put("Fecha Fallecimiento", s -> {
            if (s.getFicha().getPersonaPersona().getFFallec() != null) {
                return s.getFicha().getPersonaPersona().getFFallec().format(
                        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")
                );
            }
            return "";
        });        
        // 👉 acá vas sumando todos los campos que quieras exponer
        CAMPOS.put("Motivo de contacto", s -> s.getMotivoContactoNomencladora().getDescripcion());
        CAMPOS.put("Fecha de contacto", s -> s.getFechaContacto());
        CAMPOS.put("Referencia", s -> s.getReferencia());
    }
}
