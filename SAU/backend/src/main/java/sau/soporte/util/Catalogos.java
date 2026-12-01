package sau.soporte.util;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Catalogos{
    public static final List<String> PRIORIDADES = List.of("ALTA", "MEDIA", "BAJA");
    public static final List<String> ESTADOS = List.of("ABIERTO", "CERRADO");
    public static final Map<String, List<String>> EQUIPOS = new LinkedHashMap<>();

    static{
        EQUIPOS.put("Cajero automático", List.of("Atasco de billetes", "Sin vuelto", "No acepta efectivo", "No entrega comprobante", "Pantalla congelada"));
        EQUIPOS.put("Terminal POS", List.of("No procesa pago", "Sin conexión", "Sin papel", "Lector de tarjetas no responde"));
        EQUIPOS.put("Lector LPR", List.of("No reconoce patente", "Lectura intermitente", "Cámara sin señal", "Imagen borrosa"));
        EQUIPOS.put("Barrera", List.of("No abre", "No cierra", "Barrera bloqueada", "Impacto de vehículo"));
        EQUIPOS.put("Borna", List.of("No emite ticket", "No lee ticket", "Sin papel"));
        EQUIPOS.put("CCTV", List.of("Cámara sin imagen", "Imagen intermitente", "No graba"));
        EQUIPOS.put("TAG", List.of("No reconoce TAG", "Lectura intermitente"));
        EQUIPOS.put("Boleta electrónica", List.of("No emite boleta", "Error de impresora fiscal", "Sin folios"));
    }

    private Catalogos(){}
}
