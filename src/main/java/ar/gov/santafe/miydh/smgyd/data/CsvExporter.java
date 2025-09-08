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

            // Filas
            for (Situacion s : situaciones) {
                List<String> fila = camposSeleccionados.stream()
                        .map(campo -> {
                            Object valor = CamposExportables.CAMPOS.get(campo).apply(s);
                            return valor != null ? valor.toString() : "";
                        })
                        .toList();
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

