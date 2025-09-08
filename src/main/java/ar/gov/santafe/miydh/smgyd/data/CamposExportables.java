
package ar.gov.santafe.miydh.smgyd.data;

import java.util.*;
import java.util.function.Function;

public class CamposExportables {
    public static final Map<String, Function<Situacion, Object>> CAMPOS = new LinkedHashMap<>();

    static {
        CAMPOS.put("ID Situación", s -> s.getSituacionId());
        CAMPOS.put("Apellido", s -> s.getFicha().getPersonaPersona().getApellido());
        CAMPOS.put("Nombre", s -> s.getFicha().getPersonaPersona().getNombre());
        CAMPOS.put("Documento", s -> s.getFicha().getPersonaPersona().getNrodoc());
        CAMPOS.put("Fecha Fallecimiento", s -> {
            if (s.getFicha().getPersonaPersona().getFFallec() != null) {
                return s.getFicha().getPersonaPersona().getFFallec().format(
                        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")
                );
            }
            return "";
        });
        CAMPOS.put("Motivo", s -> s.getMotivoContactoNomencladora().getDescripcion());
        // 👉 acá vas sumando todos los campos que quieras exponer
    }
}
