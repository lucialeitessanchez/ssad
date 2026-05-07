package ar.gov.santafe.miydh.smgyd.services;

import java.util.List;

import org.springframework.stereotype.Service;

import ar.gov.santafe.miydh.smgyd.data.FichaRepository;
import ar.gov.santafe.miydh.smgyd.dto.IndicadorDTO;

@Service
public class IndicadorService {

    private final FichaRepository fichaRepository;

    public IndicadorService(FichaRepository fichaRepository) {
        this.fichaRepository = fichaRepository;
    }
    public List<IndicadorDTO> beneficiosPorEdad() {
        return fichaRepository.beneficiosPorRangoEtario();
    }

    public Long totalPersonas() {
        return fichaRepository.contarPersonasConFichaActiva();
    }

    public List<IndicadorDTO> porGenero() {
        return fichaRepository.cantidadPorGenero();
    }

    public List<IndicadorDTO> porOrientacion() {
        return fichaRepository.cantidadPorOrientacion();
    }

    public List<IndicadorDTO> porLocalidad() {
        return fichaRepository.cantidadPorLocalidad();
    }

    public List<IndicadorDTO> porDepartamento() {
        return fichaRepository.cantidadPorDepartamento();
    }
    //desde aca los de beneficios
    public Long totalBeneficiosOtorgados() {
        return fichaRepository.totalBeneficiosOtorgados();
    }

    public List<IndicadorDTO> beneficiosPorGenero() {
        return fichaRepository.beneficiosPorGenero();
    }

    public List<IndicadorDTO> beneficiosPorOrientacion() {
        return fichaRepository.beneficiosPorOrientacion();
    }

    public List<IndicadorDTO> beneficiosPorTipo() {
        return fichaRepository.beneficiosPorTipo();
    }

    public List<IndicadorDTO> beneficiosPorRangoEtario() {
        return fichaRepository.beneficiosPorRangoEtario();
    }
}