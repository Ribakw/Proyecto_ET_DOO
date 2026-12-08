package duoc.cl.archivoseguro.repository;

import duoc.cl.archivoseguro.dao.OrdenDigitalizacionDAO;
import duoc.cl.archivoseguro.dao.OrganizacionDAO;
import duoc.cl.archivoseguro.exception.CampoVacioException;
import duoc.cl.archivoseguro.exception.CodigoInvalidoException;
import duoc.cl.archivoseguro.exception.PersistenciaException;
import duoc.cl.archivoseguro.exception.ValidacionException;
import duoc.cl.archivoseguro.model.OrdenDigitalizacion;
import duoc.cl.archivoseguro.model.Organizacion;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;


public class ArchivoSeguroRepository {

    private final OrganizacionDAO organizacionDAO;
    private final OrdenDigitalizacionDAO ordenDAO;

    public ArchivoSeguroRepository(OrganizacionDAO organizacionDAO, OrdenDigitalizacionDAO ordenDAO) {
        this.organizacionDAO = organizacionDAO;
        this.ordenDAO = ordenDAO;
    }

    // ------------------------------------------------------ Organizaciones

    public void registrarOrganizacion(Organizacion organizacion)
            throws ValidacionException, PersistenciaException {
        if (organizacion == null) {
            throw new CampoVacioException("organización");
        }
        if (organizacionDAO.buscarPorCodigo(organizacion.getCodigo()).isPresent()) {
            throw new CodigoInvalidoException(
                    "Ya existe una organización con el código " + organizacion.getCodigo() + ".");
        }
        organizacionDAO.insertar(organizacion);
    }

    public List<Organizacion> listarOrganizaciones() throws PersistenciaException {
        return organizacionDAO.listarTodas();
    }

    public Optional<Organizacion> buscarOrganizacion(String codigo) throws PersistenciaException {
        return organizacionDAO.buscarPorCodigo(codigo);
    }

    // ---------------------------------------------------------- Solicitudes

    public void registrarOrden(OrdenDigitalizacion orden) throws ValidacionException, PersistenciaException {
        if (orden == null) {
            throw new CampoVacioException("solicitud");
        }
        if (ordenDAO.buscarPorCodigo(orden.getCodigo()).isPresent()) {
            throw new CodigoInvalidoException("Ya existe una solicitud con el código " + orden.getCodigo() + ".");
        }
        exigirOrganizacionRegistrada(orden);
        ordenDAO.insertar(orden);
    }

    public void actualizarOrden(OrdenDigitalizacion orden) throws ValidacionException, PersistenciaException {
        if (orden == null) {
            throw new CampoVacioException("solicitud");
        }
        if (ordenDAO.buscarPorCodigo(orden.getCodigo()).isEmpty()) {
            throw new ValidacionException("La solicitud " + orden.getCodigo() + " ya no existe.");
        }
        exigirOrganizacionRegistrada(orden);
        ordenDAO.actualizar(orden);
    }

    public void eliminarOrden(String codigo) throws PersistenciaException {
        ordenDAO.eliminar(codigo);
    }

    public List<OrdenDigitalizacion> listarOrdenes() throws PersistenciaException {
        return ordenDAO.listarTodas();
    }


    public List<OrdenDigitalizacion> buscar(String texto) throws PersistenciaException {
        List<OrdenDigitalizacion> todas = ordenDAO.listarTodas();
        if (texto == null || texto.isBlank()) {
            return todas;
        }
        String criterio = texto.trim().toLowerCase();
        List<OrdenDigitalizacion> resultado = new ArrayList<>();
        for (OrdenDigitalizacion orden : todas) {
            boolean coincideCodigo = orden.getCodigo().toLowerCase().contains(criterio);
            boolean coincideEntidad = orden.getOrganizacion().getNombre().toLowerCase().contains(criterio);
            if (coincideCodigo || coincideEntidad) {
                resultado.add(orden);
            }
        }
        return resultado;
    }


    public List<OrdenDigitalizacion> buscar(Organizacion organizacion) throws PersistenciaException {
        List<OrdenDigitalizacion> resultado = new ArrayList<>();
        for (OrdenDigitalizacion orden : ordenDAO.listarTodas()) {
            if (orden.getOrganizacion().getCodigo().equals(organizacion.getCodigo())) {
                resultado.add(orden);
            }
        }
        return resultado;
    }


    public Map<String, Integer> contarSolicitudesPorOrganizacion() throws PersistenciaException {
        return ordenDAO.contarPorOrganizacion();
    }


    public int calcularValorFinal(OrdenDigitalizacion orden, Map<String, Integer> conteos) {
        int cantidad = conteos.getOrDefault(orden.getOrganizacion().getCodigo(), 0);
        return orden.calcularValorFinal(cantidad);
    }


    private void exigirOrganizacionRegistrada(OrdenDigitalizacion orden)
            throws ValidacionException, PersistenciaException {
        String codigoOrg = orden.getOrganizacion().getCodigo();
        if (organizacionDAO.buscarPorCodigo(codigoOrg).isEmpty()) {
            throw new ValidacionException("La organización " + codigoOrg
                    + " no está registrada. Regístrela antes de guardar la solicitud.");
        }
    }
}
