package sau.soporte.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sau.soporte.dto.Dtos.IncidenteDto;
import sau.soporte.dto.Dtos.PaginaDto;
import sau.soporte.dto.Requests.CierreRequest;
import sau.soporte.dto.Requests.IncidenteRequest;
import sau.soporte.dto.Requests.SeguimientoRequest;
import sau.soporte.services.IncidenteService;

import java.util.List;

@RestController
@RequestMapping("/api/incidentes")
public class IncidenteController{
    @Autowired
    private IncidenteService service;

    @GetMapping
    public PaginaDto<IncidenteDto> listar(@RequestParam(required = false) String vista, @RequestParam(required = false) String q, @RequestParam(required = false) String prioridad, @RequestParam(required = false) String parkingId, @RequestParam(defaultValue = "1") int pagina, @RequestParam(defaultValue = "5") int tamano){
        return service.listar(vista, q, prioridad, parkingId, pagina, tamano);
    }

    @GetMapping("/{id}")
    public IncidenteDto getById(@PathVariable Long id){
        return service.buscarDto(id);
    }

    @PostMapping(consumes = "multipart/form-data")
    @ResponseStatus(HttpStatus.CREATED)
    public IncidenteDto crear(@RequestPart("incidente") IncidenteRequest r, @RequestPart(value = "fotos", required = false) List<MultipartFile> fotos){
        return service.crear(r, fotos);
    }

    @PostMapping("/{id}/seguimientos")
    public IncidenteDto seguimiento(@PathVariable Long id, @RequestBody SeguimientoRequest r){
        return service.agregarSeguimiento(id, r.mensaje());
    }

    @PostMapping("/{id}/cerrar")
    public IncidenteDto cerrar(@PathVariable Long id, @RequestBody CierreRequest r){
        return service.cerrar(id, r.resolucion());
    }
}
