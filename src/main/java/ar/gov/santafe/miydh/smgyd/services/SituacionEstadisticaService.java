package ar.gov.santafe.miydh.smgyd.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ar.gov.santafe.miydh.smgyd.data.SituacionRepository;
import ar.gov.santafe.miydh.smgyd.dto.EstadisticaDTO;

@Service
public class SituacionEstadisticaService {
    @Autowired
    private SituacionRepository situacionRepository;

    public List<EstadisticaDTO> obtenerCantidadPorGenero() {
        return situacionRepository.contarPorGenero();
    }

    public List<EstadisticaDTO> obtenerCantidadPorDepartamento() {
        return situacionRepository.contarPorDepartamento();
    }
}
