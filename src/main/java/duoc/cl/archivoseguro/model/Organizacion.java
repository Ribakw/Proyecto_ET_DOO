package duoc.cl.archivoseguro.model;

import duoc.cl.archivoseguro.exception.CampoVacioException;
import duoc.cl.archivoseguro.exception.CodigoInvalidoException;
import duoc.cl.archivoseguro.exception.CorreoInvalidoException;
import duoc.cl.archivoseguro.exception.ValidacionException;

import java.util.regex.Pattern;

/**
 * Entidad relacionada (C4): una organización puede tener cero o muchas solicitudes.
 */
public class Organizacion {

    private static final Pattern PATRON_CODIGO = Pattern.compile("^ENT-\\d{4}$");
    private static final Pattern PATRON_CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final String codigo; // inmutable después de crearla
    private String nombre;
    private String correo;

    public Organizacion(String codigo, String nombre, String correo) throws ValidacionException {
        this.codigo = validarCodigo(codigo);
        setNombre(nombre);
        setCorreo(correo);
    }

    public static String validarCodigo(String codigo) throws ValidacionException {
        if (codigo == null || codigo.isBlank()) {
            throw new CampoVacioException("código de organización");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!PATRON_CODIGO.matcher(limpio).matches()) {
            throw new CodigoInvalidoException(
                    "El código de organización debe tener el formato ENT-0001 (ENT- y cuatro dígitos).");
        }
        return limpio;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidacionException {
        if (nombre == null || nombre.isBlank()) {
            throw new CampoVacioException("nombre de la organización");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) throws ValidacionException {
        if (correo == null || correo.isBlank()) {
            throw new CampoVacioException("correo de la organización");
        }
        String limpio = correo.trim();
        if (!PATRON_CORREO.matcher(limpio).matches()) {
            throw new CorreoInvalidoException(limpio);
        }
        this.correo = limpio;
    }

    /** Se usa para mostrar la organización en un ComboBox. */
    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
