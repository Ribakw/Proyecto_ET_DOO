package duoc.cl.archivoseguro.exception;

public class CampoVacioException extends ValidacionException {
    public CampoVacioException(String campo) {
        super("El campo '" + campo + "' es obligatorio y no puede estar vacío.");
    }
}
