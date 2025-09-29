package ar.gov.santafe.miydh.smgyd.services;

import ar.gov.santafe.miydh.smgyd.data.Situacion;
import ar.gov.santafe.miydh.smgyd.dto.BusquedaSituacionesDTO;
import ar.gov.santafe.miydh.smgyd.data.CamposExportables;
import ar.gov.santafe.miydh.smgyd.data.CsvExporter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.util.List;

@Service
public class SituacionExportService {

    @Autowired
    private SituacionService situacionService;

    @Transactional
    public ByteArrayInputStream exportarCSV(BusquedaSituacionesDTO dto, List<String> campos) {
        List<Situacion> situaciones = situacionService.obtenerPorParametros(dto);

        // Forzamos la carga de colecciones lazy para evitar LazyInitializationException
        situaciones.forEach(s -> {
            if (s.getFicha() != null) {
                if (s.getFicha().getfichaSaluds() != null) s.getFicha().getfichaSaluds().size();
                if (s.getFicha().getfichaEducacions() != null) s.getFicha().getfichaEducacions().size();
                if (s.getFicha().getfichaBeneficios() != null) s.getFicha().getfichaBeneficios().size();
                if (s.getFicha().getfichaTrabajoes() != null) s.getFicha().getfichaTrabajoes().size();
                if (s.getFicha().getfichaRedAfectivas() != null) {
                    // Forzar la carga
                    s.getFicha().getfichaRedAfectivas().size();
                }
            }
        });
       /*  situaciones.forEach(s -> {
            System.out.println("Situacion " + s.getSituacionId() + " -> fichaRedAfectivas.size(): " +
                    (s.getFicha() != null && s.getFicha().getfichaRedAfectivas() != null
                            ? s.getFicha().getfichaRedAfectivas().size()
                            : "null"));
        });*/
      return CsvExporter.exportar(situaciones, campos);
    }
}
