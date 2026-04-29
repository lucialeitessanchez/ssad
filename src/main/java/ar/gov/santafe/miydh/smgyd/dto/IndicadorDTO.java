package ar.gov.santafe.miydh.smgyd.dto;

public class IndicadorDTO {
    private String descripcion;
    private Long cantidad;

    public IndicadorDTO(String descripcion, Long cantidad) {
        this.descripcion = descripcion;
        this.cantidad = cantidad;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Long getCantidad() {
        return cantidad;
    }
}
