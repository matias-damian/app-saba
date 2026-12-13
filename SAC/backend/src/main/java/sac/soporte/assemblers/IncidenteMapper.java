package sac.soporte.assemblers;

import sac.soporte.dto.Dtos.IncidenteDto;
import sac.soporte.dto.Dtos.SeguimientoDto;
import sac.soporte.model.Incidente;

public final class IncidenteMapper{
    private IncidenteMapper(){}

    public static IncidenteDto aDto(Incidente i){
        var seguimientos = i.getSeguimientos().stream().map(s -> new SeguimientoDto(s.getId(), s.getTipo(), s.getAutor(), s.getMensaje(), s.getFecha())).toList();
        return new IncidenteDto(i.getId(), i.getParkingId(), i.getParkingNombre(), i.getEquipo(), i.getFalla(), i.getPrioridad(), i.getObservaciones(), i.getAutorNombre(), i.getAutorCorreo(), i.getEstado(), i.getResultado(), i.getFechaCreacion(), i.getFechaActualizacion(), i.getFechaResolucion(), java.util.List.copyOf(i.getEvidencias()), seguimientos);
    }

}
