package duoc.cl.archivoseguro.util;

import duoc.cl.archivoseguro.exception.PersistenciaException;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Parámetros de conexión centralizados. Lee config.properties (que NO se sube a Git)
 * y entrega conexiones nuevas. Quien abre una conexión debe cerrarla (try-with-resources).
 */
public final class ConexionBD {

    private static final String ARCHIVO_CONFIG = "config.properties";
    private static Properties config;

    private ConexionBD() {
    }

    private static synchronized Properties cargarConfig() throws PersistenciaException {
        if (config == null) {
            Properties p = new Properties();
            try (FileInputStream in = new FileInputStream(ARCHIVO_CONFIG)) {
                p.load(in);
            } catch (IOException e) {
                throw new PersistenciaException("No se encontró el archivo " + ARCHIVO_CONFIG
                        + " en la carpeta del proyecto. Copie config.properties.example como "
                        + ARCHIVO_CONFIG + " y complete la contraseña.", e);
            }
            config = p;
        }
        return config;
    }

    /** Apertura de una conexión nueva. */
    public static Connection abrir() throws PersistenciaException {
        Properties p = cargarConfig();
        try {
            return DriverManager.getConnection(
                    p.getProperty("db.url"),
                    p.getProperty("db.usuario"),
                    p.getProperty("db.clave"));
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo conectar con la base de datos. "
                    + "Verifique que MySQL esté en ejecución y que " + ARCHIVO_CONFIG + " sea correcto.", e);
        }
    }

    /** Cierre seguro de una conexión (no lanza excepción si ya estaba cerrada o es null). */
    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                // Sin acción: no hay nada más que hacer si el cierre falla.
            }
        }
    }
}
