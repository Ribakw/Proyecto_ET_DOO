package duoc.cl.archivoseguro.model;

/**
 * Interfaz de negocio (C3). No es la interfaz DAO.
 * Toda solicitud que pueda describirse a sí misma implementa este contrato.
 */
public interface Resumible {
    String obtenerResumen();
}
