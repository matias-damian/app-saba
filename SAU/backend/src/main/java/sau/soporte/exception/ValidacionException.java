package sau.soporte.exception;

/** Datos de entrada inválidos o incompletos (HTTP 400). */
public class ValidacionException extends RuntimeException {
    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
