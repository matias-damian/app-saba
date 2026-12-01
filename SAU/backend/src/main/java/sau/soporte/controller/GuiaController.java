package sau.soporte.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import sau.soporte.dto.Requests.GuiaRequest;
import sau.soporte.model.Guia;
import sau.soporte.services.GuiaService;

import java.util.List;

@RestController
@RequestMapping("/api/guias")
public class GuiaController {

    @Autowired
    private GuiaService service;

    @GetMapping
    public List<Guia> listar(@RequestParam(required = false) String q) {
        return service.listar(q);
    }

    @GetMapping("/{id}")
    public Guia getById(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Guia crear(@RequestBody GuiaRequest r) {
        return service.crear(r);
    }

    @PutMapping("/{id}")
    public Guia actualizar(@PathVariable Long id, @RequestBody GuiaRequest r) {
        return service.actualizar(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
