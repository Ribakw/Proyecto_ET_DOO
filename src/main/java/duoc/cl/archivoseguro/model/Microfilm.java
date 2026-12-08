package duoc.cl.archivoseguro.model;

import duoc.cl.archivoseguro.exception.CampoVacioException;
import duoc.cl.archivoseguro.exception.ValidacionException;

/**
 * Subtipo Microfilm: formato (PDF o TIFF) e indexación (simple o detallada).
 */
public class Microfilm extends OrdenDigitalizacion {

    public enum Formato {
        PDF("PDF", 2000),
        TIFF("TIFF", 3500);

        private final String texto;
        private final int tarifa;

        Formato(String texto, int tarifa) {
            this.texto = texto;
            this.tarifa = tarifa;
        }

        public String getTexto() {
            return texto;
        }

        public int getTarifa() {
            return tarifa;
        }

        public static Formato desdeTexto(String texto) throws ValidacionException {
            if (texto == null || texto.isBlank()) {
                throw new CampoVacioException("formato");
            }
            for (Formato f : values()) {
                if (f.texto.equalsIgnoreCase(texto.trim())) {
                    return f;
                }
            }
            throw new ValidacionException("Formato no válido: " + texto + " (use PDF o TIFF).");
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    public enum Indexacion {
        SIMPLE("Simple", 0),
        DETALLADA("Detallada", 500);

        private final String texto;
        private final int recargo;

        Indexacion(String texto, int recargo) {
            this.texto = texto;
            this.recargo = recargo;
        }

        public String getTexto() {
            return texto;
        }

        public int getRecargo() {
            return recargo;
        }

        public static Indexacion desdeTexto(String texto) throws ValidacionException {
            if (texto == null || texto.isBlank()) {
                throw new CampoVacioException("indexación");
            }
            for (Indexacion i : values()) {
                if (i.texto.equalsIgnoreCase(texto.trim())) {
                    return i;
                }
            }
            throw new ValidacionException("Indexación no válida: " + texto + " (use Simple o Detallada).");
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    private Formato formato;
    private Indexacion indexacion;

    /** Solicitud nueva (estado Pendiente). */
    public Microfilm(String codigo, String descripcion, int cantidadLotes, Organizacion organizacion,
                     Formato formato, Indexacion indexacion) throws ValidacionException {
        super(codigo, descripcion, cantidadLotes, organizacion);
        setFormato(formato);
        setIndexacion(indexacion);
    }

    /** Solicitud existente (por ejemplo, leída desde la base de datos). */
    public Microfilm(String codigo, String descripcion, int cantidadLotes, Estado estado,
                     Organizacion organizacion, Formato formato, Indexacion indexacion) throws ValidacionException {
        super(codigo, descripcion, cantidadLotes, estado, organizacion);
        setFormato(formato);
        setIndexacion(indexacion);
    }

    /** lotes x (tarifa por formato + recargo por indexación). */
    @Override
    public int calcularValor() {
        return getCantidadLotes() * (formato.getTarifa() + indexacion.getRecargo());
    }

    @Override
    public String getTipo() {
        return "Microfilm";
    }

    @Override
    public String obtenerResumen() {
        return "Microfilm " + getCodigo() + " de " + getOrganizacion().getNombre()
                + ": " + getCantidadLotes() + " lote(s), formato " + formato.getTexto()
                + ", indexación " + indexacion.getTexto().toLowerCase()
                + ". Valor base: " + formatoPesos(calcularValor()) + ".";
    }

    public Formato getFormato() {
        return formato;
    }

    public void setFormato(Formato formato) throws ValidacionException {
        if (formato == null) {
            throw new CampoVacioException("formato");
        }
        this.formato = formato;
    }

    public Indexacion getIndexacion() {
        return indexacion;
    }

    public void setIndexacion(Indexacion indexacion) throws ValidacionException {
        if (indexacion == null) {
            throw new CampoVacioException("indexación");
        }
        this.indexacion = indexacion;
    }
}
