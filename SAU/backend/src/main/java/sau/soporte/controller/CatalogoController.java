package sau.soporte.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sau.soporte.util.Catalogos;

import java.util.Map;

@RestController
@RequestMapping("/api/catalogos")
public class CatalogoController{
    @GetMapping
    public Map<String, Object> catalogos(){
        return Map.of("equipos", Catalogos.EQUIPOS, "prioridades", Catalogos.PRIORIDADES, "estados", Catalogos.ESTADOS);
    }
}
