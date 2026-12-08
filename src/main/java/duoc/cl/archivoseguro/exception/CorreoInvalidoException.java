package duoc.cl.archivoseguro.exception;

public class CorreoInvalidoException extends ValidacionException {
    public CorreoInvalidoException(String correo) {
        super("El correo '" + correo + "' no tiene un formato válido (ejemplo: nombre@dominio.cl).");
    }
}
