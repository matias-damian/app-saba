package sau.soporte.exception;

/** El usuario no tiene permiso para esta operación (HTTP 403). */
public class AccesoDenegadoException extends RuntimeException {
    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
