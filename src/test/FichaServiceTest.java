package ar.gov.santafe.miydh.smgyd.services;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;

import ar.gov.santafe.miydh.smgyd.data.Beneficio;
import ar.gov.santafe.miydh.smgyd.data.Educacion;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.data.NomencladoraRepository;
import ar.gov.santafe.miydh.smgyd.data.Persona;
import ar.gov.santafe.miydh.smgyd.data.Salud;

import java.util.List;

public class FichaServiceTest {
    @Mock
    private PersonaService personaService;

    @Mock
    private SaludService saludService;

    @Mock
    private EducacionService educacionService;

    @Mock
    private BeneficioService beneficioService;

    @InjectMocks
    private FichaService fichaService;

    @Autowired
    private NomencladoraRepository nomencladoraRepository;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testObtenerFichaCompleta() {
        Integer idFicha = 1;
        Ficha ficha = new Ficha();
        ficha.setFichaId(idFicha);
        Nomencladora nomecladora = nomencladoraRepository.findByTipoNomencladorAndDescripcion("TIPO_BENEFICIO", "TUC");
        // Datos simulados
        Persona persona = new Persona();
        persona.setApellido("Garcia");
        persona.setNombre("Lucia");
        persona.setCalleLegal("Rivadavia 5546");

        Salud salud = new Salud(ficha);
        salud.setAtencionSaludMental(true);
        salud.setCausaAsistencia("blabla bla");

        Educacion educacion = new Educacion();
        
        List<Beneficio> beneficios = List.of(new Beneficio());
        beneficios.get(0).setFicha(ficha); //el primer elemento del listado
        beneficios.get(0).setTipoBeneficioNomencladora(nomecladora);

    
        // Comportamiento simulado de los mocks
        when(personaService.buscarPorDNI(String.valueOf(37445758))).thenReturn(List.of(persona));
        when(saludService.obtenerPorFicha(idFicha)).thenReturn(salud);
       // when(educacionService.buscarPorFicha(idFicha)).thenReturn(educacion);
      //  when(beneficioService.listarPorFicha(idFicha)).thenReturn(beneficios);

        // Ejecutar método real
        Ficha resultado = fichaService.obtenerPorId(idFicha);

        // Verificaciones
        assertEquals(persona, resultado.getPersonaPersona());
        assertEquals(salud, resultado.getfichaSaluds());
        assertEquals(educacion, resultado.getfichaEducacions());
        assertEquals(beneficios, resultado.getfichaBeneficios());

        // Verificamos que los mocks fueron llamados
        verify(personaService).buscarPorDNI(String.valueOf(37445758));
        verify(saludService).obtenerPorFicha(idFicha);
       // verify(educacionService).buscarPorFicha(idFicha);
        //verify(beneficioService).listarPorFicha(idFicha);
    }
}
