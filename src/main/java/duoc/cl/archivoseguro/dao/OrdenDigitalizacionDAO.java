package duoc.cl.archivoseguro.dao;

import duoc.cl.archivoseguro.exception.PersistenciaException;
import duoc.cl.archivoseguro.model.OrdenDigitalizacion;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Contrato de acceso a datos de las solicitudes (Escaneo y Microfilm). */
public interface OrdenDigitalizacionDAO {

    void insertar(OrdenDigitalizacion orden) throws PersistenciaException;

    /** Actualiza los datos editables. El código y el tipo no cambian. */
    void actualizar(OrdenDigitalizacion orden) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    Optional<OrdenDigitalizacion> buscarPorCodigo(String codigo) throws PersistenciaException;

    List<OrdenDigitalizacion> listarTodas() throws PersistenciaException;

    /** Cantidad de solicitudes por código de organización (para la variante R4). */
    Map<String, Integer> contarPorOrganizacion() throws PersistenciaException;
}
