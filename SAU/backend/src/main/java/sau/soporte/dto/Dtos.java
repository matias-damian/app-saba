package sau.soporte.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public final class Dtos{
    private Dtos(){}

    public record SeguimientoDto(Long id, String tipo, String autor, String mensaje, LocalDateTime fecha){}
    public record IncidenteDto(Long id, String parkingId, String parkingNombre, String equipo, String falla, String prioridad, String observaciones, String autorNombre, String autorCorreo, String estado, String resultado, LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion, LocalDateTime fechaResolucion, List<String> evidencias, List<SeguimientoDto> seguimientos){}
    public record PaginaDto<T>(List<T> contenido, long total, int pagina, int tamano, int totalPaginas, Map<String, Long> conteos){}
    public record ActividadDto(Long incidenteId, String mensaje, LocalDateTime fecha){}
    public record ResumenDto(long abiertos, long cerrados, long pendientes, long total, List<ActividadDto> actividad){}
}
