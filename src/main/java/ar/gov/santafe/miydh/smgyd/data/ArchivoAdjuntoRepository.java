package ar.gov.santafe.miydh.smgyd.data;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ArchivoAdjuntoRepository extends JpaRepository<ArchivoAdjunto, Long>, JpaSpecificationExecutor<ArchivoAdjunto>{
    @Query("SELECT a FROM ArchivoAdjunto a WHERE a.nombreArchivo = :nombreArchivo AND a.id_owner = :idOwner")
    ArchivoAdjunto findByNombreAndOwner(@Param("nombreArchivo") String nombreArchivo, @Param("idOwner") Long idOwner);
    
    @Query("SELECT b FROM ArchivoAdjunto b WHERE b.id_owner = :ownerId")
    List<ArchivoAdjunto> findAllByArchivoOwner(@Param("ownerId") Long ownerId);
    
    @Query("SELECT b.nombreArchivo FROM ArchivoAdjunto b WHERE b.id_owner = :ownerId")
    List<String> findNombresByOwnerId(@Param("ownerId") Long anIdOwner);

    @Query("SELECT new ar.gov.santafe.miydh.smgyd.data.ArchivoAdjuntoDTO(a.id, a.id_owner, a.nombreArchivo, a.fechaHoraSubida, a.tamanioArchivo, a.mimeType) " +
           "FROM ArchivoAdjunto a WHERE a.id_owner = :idOwner")
    List<ArchivoAdjuntoDTO> findByIdOwnerWithoutData(@Param("idOwner") Long idOwner);
    
}
