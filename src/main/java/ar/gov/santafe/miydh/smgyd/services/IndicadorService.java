package ar.gov.santafe.miydh.smgyd.services;

import java.util.ArrayList;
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

    public Long totalConBeneficio() {
        return fichaRepository.totalConBeneficio();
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

    List<Object[]> resultados = fichaRepository.beneficiosPorRangoEtario();

    List<IndicadorDTO> lista = new ArrayList<>();

    for (Object[] fila : resultados) {
        String nombre = (String) fila[0];
        Long cantidad = ((Number) fila[1]).longValue();

        lista.add(new IndicadorDTO(nombre, cantidad));
    }

    return lista;
}

        //filtros para localidad beneficios informe

        public Long totalConBeneficioPorLocalidad(String localidad) {
            return fichaRepository.totalConBeneficioPorLocalidad(localidad);
        }
        
        public Long totalBeneficiosOtorgadosPorLocalidad(String localidad) {
            return fichaRepository.totalBeneficiosOtorgadosPorLocalidad(localidad);
        }
        
        public List<IndicadorDTO> beneficiosPorTipoPorLocalidad(String localidad) {
            return fichaRepository.beneficiosPorTipoPorLocalidad(localidad);
        }
        
        public List<IndicadorDTO> beneficiosPorGeneroPorLocalidad(String localidad) {
            return fichaRepository.beneficiosPorGeneroPorLocalidad(localidad);
        }
        
        public List<IndicadorDTO> beneficiosPorOrientacionPorLocalidad(String localidad) {
            return fichaRepository.beneficiosPorOrientacionPorLocalidad(localidad);
        }
        
        public List<IndicadorDTO> beneficiosPorRangoEtarioPorLocalidad(String localidad) {
            List<Object[]> resultados = fichaRepository.beneficiosPorRangoEtarioPorLocalidad(localidad);
            List<IndicadorDTO> lista = new ArrayList<>();
            for (Object[] fila : resultados) {
                String nombre = (String) fila[0];
                Long cantidad = ((Number) fila[1]).longValue();
                lista.add(new IndicadorDTO(nombre, cantidad));
            }
            return lista;
        }
}