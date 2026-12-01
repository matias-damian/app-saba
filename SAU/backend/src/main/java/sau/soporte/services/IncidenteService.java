package sau.soporte.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import sau.soporte.assemblers.IncidenteMapper;
import sau.soporte.dto.Dtos.IncidenteDto;
import sau.soporte.dto.Dtos.PaginaDto;
import sau.soporte.dto.Requests.IncidenteRequest;
import sau.soporte.exception.ConflictoException;
import sau.soporte.exception.RecursoNoEncontradoException;
import sau.soporte.exception.ValidacionException;
import sau.soporte.model.Incidente;
import sau.soporte.repository.IncidenteRepository;
import sau.soporte.util.Catalogos;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@Transactional
public class IncidenteService{
    @Autowired
    private IncidenteRepository incidenteRepository;

    @Autowired
    private EvidenciaService evidenciaService;

    @Transactional(readOnly = true)
    public PaginaDto<IncidenteDto> listar(String vista, String q, String prioridad, String parkingId, int pagina, int tamano){
        var todos = incidenteRepository.findAllByOrderByFechaActualizacionDesc().stream()
                .filter(i -> vacio(parkingId) || parkingId.equals(i.getParkingId())).toList();
        Map<String, Long> conteos = Map.of("todos", (long) todos.size(), "abiertos", todos.stream().filter(i -> "ABIERTO".equals(i.getEstado())).count(), "cerrados", todos.stream().filter(i -> "CERRADO".equals(i.getEstado())).count());
        String texto = q == null ? "" : q.trim().toLowerCase(Locale.ROOT).replaceFirst("^inc-", "");
        var filtrados = todos.stream()
                .filter(i -> vacio(vista) || "todos".equals(vista) || ("abiertos".equals(vista) ? "ABIERTO" : "CERRADO").equals(i.getEstado()))
                .filter(i -> vacio(prioridad) || prioridad.equals(i.getPrioridad()))
                .filter(i -> texto.isEmpty() || (i.getId() + " " + i.getParkingNombre() + " " + i.getEquipo() + " " + i.getFalla() + " " + i.getAutorNombre()).toLowerCase(Locale.ROOT).contains(texto)).toList();
        int t = Math.min(Math.max(tamano, 1), 100);
        int total = filtrados.size();
        int paginas = Math.max(1, (total + t - 1) / t);
        int p = Math.min(Math.max(pagina, 1), paginas);
        var contenido = filtrados.subList(Math.min((p - 1) * t, total), Math.min(p * t, total)).stream().map(IncidenteMapper::aDto).toList();
        return new PaginaDto<>(contenido, total, p, t, paginas, conteos);
    }

    @Transactional(readOnly = true)
    public IncidenteDto buscarDto(Long id){
        return IncidenteMapper.aDto(buscar(id));
    }

    public IncidenteDto crear(IncidenteRequest r, List<MultipartFile> fotos){
        if (r == null || vacio(r.parkingId()) || vacio(r.parkingNombre()) || vacio(r.autorNombre()) || vacio(r.autorCorreo())){
            throw new ValidacionException("Faltan los datos del estacionamiento o del operador");
        }
        if (vacio(r.observaciones()) || r.observaciones().trim().length() < 10 || r.observaciones().trim().length() > 4000){
            throw new ValidacionException("Las observaciones deben tener entre 10 y 4000 caracteres");
        }
        if (r.prioridad() == null || !Catalogos.PRIORIDADES.contains(r.prioridad())){
            throw new ValidacionException("Selecciona una prioridad");
        }
        if (!Catalogos.EQUIPOS.containsKey(r.equipo()) || r.falla() == null || !Catalogos.EQUIPOS.get(r.equipo()).contains(r.falla())){
            throw new ValidacionException("Selecciona un equipo y una falla válida");
        }
        Incidente i = new Incidente();
        i.setParkingId(r.parkingId());
        i.setParkingNombre(r.parkingNombre());
        i.setEquipo(r.equipo());
        i.setFalla(r.falla());
        i.setPrioridad(r.prioridad());
        i.setObservaciones(r.observaciones().trim());
        i.setAutorNombre(r.autorNombre().trim());
        i.setAutorCorreo(r.autorCorreo().trim());
        i.setEstado("ABIERTO");
        i.setFechaCreacion(LocalDateTime.now());
        i.setEvidencias(evidenciaService.guardar(fotos));
        i.agregar("APERTURA", i.getAutorNombre(), "Incidente registrado", i.getFechaCreacion());
        return IncidenteMapper.aDto(incidenteRepository.save(i));
    }

    public IncidenteDto agregarSeguimiento(Long id, String mensaje){
        Incidente i = buscarEditable(id);
        validarTexto(mensaje, "Escribe el seguimiento");
        i.agregar("SEGUIMIENTO", "SAU", mensaje.trim(), LocalDateTime.now());
        return IncidenteMapper.aDto(incidenteRepository.save(i));
    }

    public IncidenteDto cerrar(Long id, String resolucion){
        Incidente i = buscarEditable(id);
        validarTexto(resolucion, "Escribe el resultado antes de cerrar");
        i.setResultado(resolucion.trim());
        i.setEstado("CERRADO");
        i.setFechaResolucion(LocalDateTime.now());
        i.agregar("CIERRE", "SAU", i.getResultado(), i.getFechaResolucion());
        return IncidenteMapper.aDto(incidenteRepository.save(i));
    }

    private Incidente buscar(Long id){
        return incidenteRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Incidente no encontrado"));
    }

    private Incidente buscarEditable(Long id){
        Incidente i = buscar(id);
        if ("CERRADO".equals(i.getEstado())){
            throw new ConflictoException("El incidente está cerrado");
        }
        return i;
    }

    private void validarTexto(String texto, String mensaje){
        if (vacio(texto)){
            throw new ValidacionException(mensaje);
        }
        if (texto.trim().length() > 4000){
            throw new ValidacionException("El texto no puede superar los 4000 caracteres");
        }
    }

    private boolean vacio(String texto){
        return texto == null || texto.isBlank();
    }
}
