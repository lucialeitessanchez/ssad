package ar.gov.santafe.miydh.smgyd.data;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;


public interface PersonaRepository extends JpaRepository<Persona, Long>, JpaSpecificationExecutor<Persona> {
    public List<Persona> findByNrodoc(String nrodoc);
    public List<Persona> findByNrodocContaining(String nrodoc);
}
