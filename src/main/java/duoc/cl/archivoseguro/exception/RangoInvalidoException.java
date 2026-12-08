package duoc.cl.archivoseguro.exception;

public class RangoInvalidoException extends ValidacionException {
    public RangoInvalidoException(String campo, int minimo, int maximo) {
        super("El campo '" + campo + "' debe estar entre " + minimo + " y " + maximo + ".");
    }
}
