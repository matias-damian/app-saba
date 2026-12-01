package sau.soporte.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sau.soporte.dto.Dtos.ActividadDto;
import sau.soporte.dto.Dtos.ResumenDto;
import sau.soporte.repository.IncidenteRepository;

import java.util.Comparator;

@Service
@Transactional(readOnly = true)
public class ResumenService{
    @Autowired
    private IncidenteRepository incidenteRepository;

    public ResumenDto resumen(){
        var todos = incidenteRepository.findAll();
        long abiertos = todos.stream().filter(i -> "ABIERTO".equals(i.getEstado())).count();
        long pendientes = todos.stream().filter(i -> "ABIERTO".equals(i.getEstado()) && i.getSeguimientos().stream().noneMatch(s -> "SEGUIMIENTO".equals(s.getTipo()))).count();
        var actividad = todos.stream().flatMap(i -> i.getSeguimientos().stream().map(s -> new ActividadDto(i.getId(), s.getAutor() + ": " + s.getMensaje(), s.getFecha())))
                .sorted(Comparator.comparing(ActividadDto::fecha).reversed()).limit(5).toList();
        return new ResumenDto(abiertos, todos.size() - abiertos, pendientes, todos.size(), actividad);
    }
}
