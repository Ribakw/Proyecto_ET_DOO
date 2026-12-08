package duoc.cl.archivoseguro.model;

import duoc.cl.archivoseguro.exception.CampoVacioException;
import duoc.cl.archivoseguro.exception.CodigoInvalidoException;
import duoc.cl.archivoseguro.exception.RangoInvalidoException;
import duoc.cl.archivoseguro.exception.ValidacionException;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Clase abstracta (C1): datos comunes de toda solicitud de digitalización.
 * Cada subtipo (Escaneo, Microfilm) agrega sus atributos y redefine calcularValor().
 */
public abstract class OrdenDigitalizacion implements Resumible {

    /** Estados del flujo (C6). */
    public enum Estado {
        PENDIENTE("Pendiente"),
        EN_PROCESO("En proceso"),
        FINALIZADA("Finalizada");

        private final String texto;

        Estado(String texto) {
            this.texto = texto;
        }

        public String getTexto() {
            return texto;
        }

        public static Estado desdeTexto(String texto) throws ValidacionException {
            if (texto == null || texto.isBlank()) {
                throw new CampoVacioException("estado");
            }
            for (Estado e : values()) {
                if (e.texto.equalsIgnoreCase(texto.trim())) {
                    return e;
                }
            }
            throw new ValidacionException("Estado no válido: " + texto);
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    // Variante R4: 10% de descuento si la entidad tiene 3 o más solicitudes.
    public static final int MIN_SOLICITUDES_PARA_DESCUENTO = 3;
    public static final double PORCENTAJE_DESCUENTO = 0.10;

    public static final int LOTES_MIN = 1;
    public static final int LOTES_MAX = 100;

    private static final Pattern PATRON_CODIGO = Pattern.compile("^DIG-\\d{4}$");

    private final String codigo; // inmutable (C5)
    private String descripcion;
    private int cantidadLotes;
    private Estado estado;
    private Organizacion organizacion;

    /** Constructor para una solicitud nueva: siempre inicia en Pendiente (C6). */
    protected OrdenDigitalizacion(String codigo, String descripcion, int cantidadLotes,
                                  Organizacion organizacion) throws ValidacionException {
        this(codigo, descripcion, cantidadLotes, Estado.PENDIENTE, organizacion);
    }

    /** Constructor para reconstruir una solicitud existente (por ejemplo, leída desde la BD). */
    protected OrdenDigitalizacion(String codigo, String descripcion, int cantidadLotes,
                                  Estado estado, Organizacion organizacion) throws ValidacionException {
        this.codigo = validarCodigo(codigo);
        setDescripcion(descripcion);
        setCantidadLotes(cantidadLotes);
        setEstado(estado);
        setOrganizacion(organizacion);
    }

    public static String validarCodigo(String codigo) throws ValidacionException {
        if (codigo == null || codigo.isBlank()) {
            throw new CampoVacioException("código de la solicitud");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!PATRON_CODIGO.matcher(limpio).matches()) {
            throw new CodigoInvalidoException(
                    "El código de la solicitud debe tener el formato DIG-0001 (DIG- y cuatro dígitos).");
        }
        return limpio;
    }

    // ---------- Polimorfismo ----------

    /** Valor base en pesos chilenos, sin descuento. Cada subtipo lo redefine (C2). */
    public abstract int calcularValor();

    /** Nombre del tipo ("Escaneo" o "Microfilm"). */
    public abstract String getTipo();

    // ---------- Sobrecarga de calcularValorFinal ----------

    /** Valor sin descuento. */
    public int calcularValorFinal() {
        return calcularValor();
    }

    /**
     * Valor con la variante R4: si la entidad tiene 3 o más solicitudes (contando esta),
     * se aplica 10% de descuento.
     */
    public int calcularValorFinal(int cantidadSolicitudesEntidad) {
        int base = calcularValor();
        if (cantidadSolicitudesEntidad >= MIN_SOLICITUDES_PARA_DESCUENTO) {
            return (int) Math.round(base * (1 - PORCENTAJE_DESCUENTO));
        }
        return base;
    }

    /** Formato de pesos chilenos, por ejemplo 12000 -> "$12.000". */
    protected static String formatoPesos(int monto) {
        return "$" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL")).format(monto);
    }

    // ---------- Getters y setters (el código no tiene setter) ----------

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) throws ValidacionException {
        if (descripcion == null || descripcion.isBlank()) {
            throw new CampoVacioException("descripción");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidadLotes() {
        return cantidadLotes;
    }

    public void setCantidadLotes(int cantidadLotes) throws ValidacionException {
        if (cantidadLotes < LOTES_MIN || cantidadLotes > LOTES_MAX) {
            throw new RangoInvalidoException("cantidad de lotes", LOTES_MIN, LOTES_MAX);
        }
        this.cantidadLotes = cantidadLotes;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) throws ValidacionException {
        if (estado == null) {
            throw new CampoVacioException("estado");
        }
        this.estado = estado;
    }

    public Organizacion getOrganizacion() {
        return organizacion;
    }

    public void setOrganizacion(Organizacion organizacion) throws ValidacionException {
        if (organizacion == null) {
            throw new CampoVacioException("organización");
        }
        this.organizacion = organizacion;
    }

    @Override
    public String toString() {
        return codigo + " - " + getTipo();
    }
}
