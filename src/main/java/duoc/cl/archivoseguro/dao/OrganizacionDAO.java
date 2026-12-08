package duoc.cl.archivoseguro.dao;

import duoc.cl.archivoseguro.exception.PersistenciaException;
import duoc.cl.archivoseguro.model.Organizacion;

import java.util.List;
import java.util.Optional;

/** Contrato de acceso a datos de Organizacion. */
public interface OrganizacionDAO {

    void insertar(Organizacion organizacion) throws PersistenciaException;

    Optional<Organizacion> buscarPorCodigo(String codigo) throws PersistenciaException;

    List<Organizacion> listarTodas() throws PersistenciaException;
}
