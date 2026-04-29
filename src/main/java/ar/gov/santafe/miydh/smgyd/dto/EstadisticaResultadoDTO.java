package ar.gov.santafe.miydh.smgyd.dto;

import java.util.List;

public class EstadisticaResultadoDTO {
    private List<String> categorias;
    private Long cantidad;

    public EstadisticaResultadoDTO(List<String> categorias, Long cantidad) {
        this.categorias = categorias;
        this.cantidad = cantidad;
    }

    public List<String> getCategorias() {
        return categorias;
    }

    public Long getCantidad() {
        return cantidad;
    }
}
