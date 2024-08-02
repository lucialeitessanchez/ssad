package ar.gov.santafe.miydh.smgyd.data;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ArchivoAdjuntoRepository extends JpaRepository<ArchivoAdjunto, Long>, JpaSpecificationExecutor<ArchivoAdjunto>{
    @Query("SELECT a FROM ArchivoAdjunto a WHERE a.nombreArchivo = :nombreArchivo AND a.id_owner = :idOwner")
    ArchivoAdjunto findByNombreAndOwner(@Param("nombreArchivo") String nombreArchivo, @Param("idOwner") Long idOwner);
    
    @Query("SELECT b FROM ArchivoAdjunto b WHERE b.id_owner = :ownerId")
    List<ArchivoAdjunto> findAllByArchivoOwner(@Param("ownerId") Long ownerId);
    
    @Query("SELECT b.nombreArchivo FROM ArchivoAdjunto b WHERE b.id_owner = :ownerId AND b.origen = :origen")
    List<String> findNombresByOwnerIdAndOrigen(@Param("ownerId") Long anIdOwner, @Param("origen") String origen);

    @Query("SELECT new ar.gov.santafe.miydh.smgyd.data.ArchivoAdjuntoDTO(a.id, a.id_owner, a.nombreArchivo, a.fechaHoraSubida, a.tamanioArchivo, a.mimeType) " +
       "FROM ArchivoAdjunto a WHERE a.id_owner = :idOwner AND a.origen = :origen")
    List<ArchivoAdjuntoDTO> findByIdOwnerAndOrigenWithoutData(@Param("idOwner") Long idOwner, @Param("origen") String origen);

    Optional<ArchivoAdjunto> findById(Long idArchivo);
    
}
