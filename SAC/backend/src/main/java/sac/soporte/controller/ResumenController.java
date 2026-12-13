package sac.soporte.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sac.soporte.dto.Dtos.ResumenDto;
import sac.soporte.services.ResumenService;

@RestController
@RequestMapping("/api/resumen")
public class ResumenController {

    @Autowired
    private ResumenService service;

    @GetMapping
    public ResumenDto resumen() {
        return service.resumen();
    }
}
