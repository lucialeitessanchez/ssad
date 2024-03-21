package ar.gov.santafe.miydh.smgyd.services;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.FichaRepository;

@Service
public class FichaService {
    @Autowired
    private FichaRepository fr;

    public List<Ficha> buscarPorDNI(String value) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'buscarPorDNI'");
    }

    public List<Ficha> buscarPorId(int idFicha) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'buscarPorId'");
    }

    public void crearFicha(String value) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'crearFicha'");
    }

    /*
    public List<Ficha> buscarPorDNI(String aDNI){
        return fr.findByDniContaining(aDNI);
    }
    public Boolean crearFicha(String dniTitular){
        //cuando se crea una nueva ficha, se deben crear todas las entidades asociadas con sus campos vaciós(trabajo, datos personales, etc)
        //pendiente hasta que existan las entidades
        Ficha nuevaFicha=new Ficha(LocalDate.now(), null, dniTitular);
        Ficha persistedFicha=fr.save(nuevaFicha);
        if(persistedFicha.getId()>0){
            return true;
        }else return false;
    }
    public List<Ficha> buscarPorId(Long anId) {
        List<Ficha> result=new ArrayList<Ficha>();
        Optional<Ficha> fichaBuscada=fr.findById(anId);
        if(fichaBuscada.isPresent()){
            result.add(fichaBuscada.get());
        }
        return result;
    }*/
}
