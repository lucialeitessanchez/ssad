package ar.gov.santafe.miydh.smgyd.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ar.gov.santafe.miydh.smgyd.services.EstadisticasService;

@RestController
@RequestMapping("/api/estadisticas")
public class EstadisticasController {

    @Autowired
    private EstadisticasService estadisticasService;

    @GetMapping("/genero")
    public Map<String, Long> porGenero() {
        return estadisticasService.obtenerPorGenero();
    }

    @GetMapping("/obraSocial")
    public Map<String, Long> porObraSocial() {
        return estadisticasService.obtenerPorObraSocial();
    }
}