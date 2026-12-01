package sau.soporte.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import sau.soporte.dto.Requests.ContactoRequest;
import sau.soporte.model.ContactoPersonal;
import sau.soporte.services.ContactoService;

import java.util.List;

@RestController
@RequestMapping("/api/contactos")
public class ContactoController{
    @Autowired
    private ContactoService service;

    @GetMapping
    public List<ContactoPersonal> listar(@RequestParam(required = false) String q){
        return service.listar(q);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContactoPersonal crear(@RequestBody ContactoRequest r){
        return service.crear(r);
    }

    @PutMapping("/{id}")
    public ContactoPersonal actualizar(@PathVariable Long id, @RequestBody ContactoRequest r){
        return service.actualizar(id, r);
    }
}
