package duoc.cl.archivoseguro.model;

import duoc.cl.archivoseguro.exception.CampoVacioException;
import duoc.cl.archivoseguro.exception.RangoInvalidoException;
import duoc.cl.archivoseguro.exception.ValidacionException;

/**
 * Subtipo Escaneo: páginas (1 a 500) y resolución (normal o alta).
 */
public class Escaneo extends OrdenDigitalizacion {

    public enum Resolucion {
        NORMAL("Normal", 50),
        ALTA("Alta", 150);

        private final String texto;
        private final int tarifaPorPagina;

        Resolucion(String texto, int tarifaPorPagina) {
            this.texto = texto;
            this.tarifaPorPagina = tarifaPorPagina;
        }

        public String getTexto() {
            return texto;
        }

        public int getTarifaPorPagina() {
            return tarifaPorPagina;
        }

        public static Resolucion desdeTexto(String texto) throws ValidacionException {
            if (texto == null || texto.isBlank()) {
                throw new CampoVacioException("resolución");
            }
            for (Resolucion r : values()) {
                if (r.texto.equalsIgnoreCase(texto.trim())) {
                    return r;
                }
            }
            throw new ValidacionException("Resolución no válida: " + texto + " (use Normal o Alta).");
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    public static final int PAGINAS_MIN = 1;
    public static final int PAGINAS_MAX = 500;

    private int paginas;
    private Resolucion resolucion;

    /** Solicitud nueva (estado Pendiente). */
    public Escaneo(String codigo, String descripcion, int cantidadLotes, Organizacion organizacion,
                   int paginas, Resolucion resolucion) throws ValidacionException {
        super(codigo, descripcion, cantidadLotes, organizacion);
        setPaginas(paginas);
        setResolucion(resolucion);
    }

    /** Solicitud existente (por ejemplo, leída desde la base de datos). */
    public Escaneo(String codigo, String descripcion, int cantidadLotes, Estado estado,
                   Organizacion organizacion, int paginas, Resolucion resolucion) throws ValidacionException {
        super(codigo, descripcion, cantidadLotes, estado, organizacion);
        setPaginas(paginas);
        setResolucion(resolucion);
    }

    /** lotes x páginas x tarifa por página. */
    @Override
    public int calcularValor() {
        return getCantidadLotes() * paginas * resolucion.getTarifaPorPagina();
    }

    @Override
    public String getTipo() {
        return "Escaneo";
    }

    @Override
    public String obtenerResumen() {
        return "Escaneo " + getCodigo() + " de " + getOrganizacion().getNombre()
                + ": " + getCantidadLotes() + " lote(s), " + paginas + " página(s), resolución "
                + resolucion.getTexto().toLowerCase() + ". Valor base: " + formatoPesos(calcularValor()) + ".";
    }

    public int getPaginas() {
        return paginas;
    }

    public void setPaginas(int paginas) throws ValidacionException {
        if (paginas < PAGINAS_MIN || paginas > PAGINAS_MAX) {
            throw new RangoInvalidoException("páginas", PAGINAS_MIN, PAGINAS_MAX);
        }
        this.paginas = paginas;
    }

    public Resolucion getResolucion() {
        return resolucion;
    }

    public void setResolucion(Resolucion resolucion) throws ValidacionException {
        if (resolucion == null) {
            throw new CampoVacioException("resolución");
        }
        this.resolucion = resolucion;
    }
}
