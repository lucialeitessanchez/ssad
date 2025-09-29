package ar.gov.santafe.miydh.smgyd.data;

import java.io.*;
import java.util.List;

public class CsvExporter {

    public static ByteArrayInputStream exportar(List<Situacion> situaciones, List<String> camposSeleccionados) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PrintWriter writer = new PrintWriter(new OutputStreamWriter(out, "UTF-8"));

            // Encabezados
            writer.println(String.join(";", camposSeleccionados));
            System.out.println("Claves en CAMPOS: " + CamposExportables.CAMPOS.keySet());
            // Filas
            for (Situacion s : situaciones) {
                List<String> fila = camposSeleccionados.stream()
                        .map(campo -> {
                            try {
                                Object valor = CamposExportables.CAMPOS.get(campo).apply(s);
                                return (valor instanceof String) ? (String) valor : (valor != null ? valor.toString() : "");
                            } catch (Exception e) {
                                System.err.println("❌ Error en campo '" + campo + 
                                "' para situacion ID=" + s.getSituacionId() + 
                                " -> " + e.getClass().getSimpleName() + ": " + e.getMessage());
                                e.printStackTrace(System.err);
                                return "Error1";
                            }
                        })
                        .toList();

                // Unir la fila con ; y escribir en CSV
                writer.println(String.join(";", fila));
            }

            writer.flush();
            return new ByteArrayInputStream(out.toByteArray());
        } catch (Exception e) {
            e.printStackTrace();
            return new ByteArrayInputStream(new byte[0]);
        }
    }
}

