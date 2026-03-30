package ar.gov.santafe.miydh.smgyd.services;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ar.gov.santafe.miydh.smgyd.data.FichaRepository;

@Service
public class EstadisticasService {

    @Autowired
    private FichaRepository fichaRepository;

    public Map<String, Long> obtenerPorGenero() {
        return fichaRepository.countByGenero().stream()
            .collect(Collectors.toMap(
                arr -> (String) arr[0],
                arr -> (Long) arr[1]
            ));
    }

    public Map<String, Long> obtenerPorObraSocial() {
        return fichaRepository.countByObraSocial().stream()
            .collect(Collectors.toMap(
                arr -> (Boolean) arr[0] ? "Con obra social" : "Sin obra social",
                arr -> (Long) arr[1]
            ));
    }
}