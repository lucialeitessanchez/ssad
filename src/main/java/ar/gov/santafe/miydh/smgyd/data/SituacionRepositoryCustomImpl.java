package ar.gov.santafe.miydh.smgyd.data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.vaadin.flow.component.notification.Notification;

import ar.gov.santafe.miydh.smgyd.dto.BusquedaSituacionesDTO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

@Repository
public class SituacionRepositoryCustomImpl implements SituacionRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Situacion> findByParametros(BusquedaSituacionesDTO busquedaSituacionesDTO) {
      
            
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Situacion> query = cb.createQuery(Situacion.class);
        Root<Situacion> situacion = query.from(Situacion.class);

        // Realizar los joins necesarios
        Join<Situacion, Ficha> fichaJoin = situacion.join("ficha");
        Join<Ficha, Persona> personaJoin = fichaJoin.join("persona");
        
        List<Predicate> predicates = new ArrayList<>();
     
        if (busquedaSituacionesDTO.getFicha() != null) {
            predicates.add(cb.equal(situacion.get("ficha"), busquedaSituacionesDTO.getFicha()));
        }

        if (busquedaSituacionesDTO.getEquipo() != null) {
            predicates.add(cb.equal(situacion.get("equipo"), busquedaSituacionesDTO.getEquipo()));
        }

        if (busquedaSituacionesDTO.getNrodoc() != null && !busquedaSituacionesDTO.getNrodoc().isEmpty()) {
            predicates.add(cb.equal(personaJoin.get("nrodoc"), busquedaSituacionesDTO.getNrodoc()));
        }
       
        if (busquedaSituacionesDTO.getMotivoContactoNomencladora() != null) {
            predicates.add(cb.equal(situacion.get("motivoContactoNomencladora"), busquedaSituacionesDTO.getMotivoContactoNomencladora()));
        }

        if (busquedaSituacionesDTO.getFechaDesde() != null && busquedaSituacionesDTO.getFechaHasta() != null) {
            predicates.add(cb.between(situacion.get("fechaContacto"), busquedaSituacionesDTO.getFechaDesde(), busquedaSituacionesDTO.getFechaHasta()));
        }

        if (busquedaSituacionesDTO.getLocalidad() != null) {
            predicates.add(cb.equal(personaJoin.get("localidadReal"), busquedaSituacionesDTO.getLocalidad()));
        }
        if (busquedaSituacionesDTO.getApellido() != null) {
//            predicates.add(cb.equal (personaJoin.get("apellido"), busquedaSituacionesDTO.getApellido()));
            predicates.add(cb.like(personaJoin.get("apellido"), "%" + busquedaSituacionesDTO.getApellido() + "%"));

        }

        query.where(cb.and(predicates.toArray(new Predicate[0])));
       
        System.out.println(query.toString());
        return entityManager.createQuery(query).getResultList();
    }

}
