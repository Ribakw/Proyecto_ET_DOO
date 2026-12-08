package duoc.cl.archivoseguro.util;

import java.text.NumberFormat;
import java.util.Locale;

public final class Formato {

    private Formato() {
    }

    public static String pesos(int monto) {
        return "$" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL")).format(monto);
    }
}
