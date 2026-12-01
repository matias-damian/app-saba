package sau.soporte.dto;

public final class Requests{
    private Requests(){}

    public record LoginRequest(String password){}
    public record IncidenteRequest(String parkingId, String parkingNombre, String equipo, String falla, String prioridad, String observaciones, String autorNombre, String autorCorreo){}
    public record SeguimientoRequest(String mensaje){}
    public record CierreRequest(String resolucion){}
    public record GuiaRequest(String titulo, String contenido){}
    public record ContactoRequest(String nombre, String telefono){}
}
