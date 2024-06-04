package ar.gov.santafe.miydh.smgyd.data;

public class ArchivoAdjuntoDTO {
    private Long id;
    private Long id_owner;
    private String nombreArchivo;
    private String fechaHoraSubida;
    private String tamanioArchivo;
    private String mimeType;

    public ArchivoAdjuntoDTO(Long id, Long id_owner, String nombreArchivo, String fechaHoraSubida, String tamanioArchivo, String mimeType) {
        this.id = id;
        this.id_owner = id_owner;
        this.nombreArchivo = nombreArchivo;
        this.fechaHoraSubida = fechaHoraSubida;
        this.tamanioArchivo = tamanioArchivo;
        this.mimeType = mimeType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId_owner() {
        return id_owner;
    }

    public void setId_owner(Long id_owner) {
        this.id_owner = id_owner;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    public void setNombreArchivo(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    public String getFechaHoraSubida() {
        return fechaHoraSubida;
    }

    public void setFechaHoraSubida(String fechaHoraSubida) {
        this.fechaHoraSubida = fechaHoraSubida;
    }

    public String getTamanioArchivo() {
        return tamanioArchivo;
    }

    public void setTamanioArchivo(String tamanioArchivo) {
        this.tamanioArchivo = tamanioArchivo;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }
    
}
