package ar.gov.santafe.miydh.smgyd.dto;

public class EstadisticaDTO {
    private String categoria;
    private Long cantidad;

    public EstadisticaDTO(String categoria, Long cantidad) {
        this.categoria = categoria;
        this.cantidad = cantidad;
    }

    public String getCategoria() {
        return categoria;
    }

    public Long getCantidad() {
        return cantidad;
    }
}
