package duoc.cl.archivoseguro.dao;

import duoc.cl.archivoseguro.exception.PersistenciaException;
import duoc.cl.archivoseguro.exception.ValidacionException;
import duoc.cl.archivoseguro.model.Escaneo;
import duoc.cl.archivoseguro.model.Microfilm;
import duoc.cl.archivoseguro.model.OrdenDigitalizacion;
import duoc.cl.archivoseguro.model.Organizacion;
import duoc.cl.archivoseguro.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementación JDBC de OrdenDigitalizacionDAO.
 * Los datos comunes viven en orden_digitalizacion y los propios de cada tipo en escaneo o microfilm.
 */
public class OrdenDigitalizacionDAOImpl implements OrdenDigitalizacionDAO {

    private static final String SELECT_BASE =
            "SELECT o.codigo, o.descripcion, o.cantidad_lotes, o.estado, o.tipo, "
                    + "o.codigo_organizacion, g.nombre AS nombre_org, g.correo AS correo_org, "
                    + "e.paginas, e.resolucion, m.formato, m.indexacion "
                    + "FROM orden_digitalizacion o "
                    + "JOIN organizacion g ON g.codigo = o.codigo_organizacion "
                    + "LEFT JOIN escaneo e ON e.codigo_orden = o.codigo "
                    + "LEFT JOIN microfilm m ON m.codigo_orden = o.codigo ";

    private static final String INSERT_ORDEN =
            "INSERT INTO orden_digitalizacion "
                    + "(codigo, descripcion, cantidad_lotes, estado, tipo, codigo_organizacion) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String INSERT_ESCANEO =
            "INSERT INTO escaneo (codigo_orden, paginas, resolucion) VALUES (?, ?, ?)";
    private static final String INSERT_MICROFILM =
            "INSERT INTO microfilm (codigo_orden, formato, indexacion) VALUES (?, ?, ?)";

    private static final String UPDATE_ORDEN =
            "UPDATE orden_digitalizacion SET descripcion = ?, cantidad_lotes = ?, estado = ?, "
                    + "codigo_organizacion = ? WHERE codigo = ?";
    private static final String UPDATE_ESCANEO =
            "UPDATE escaneo SET paginas = ?, resolucion = ? WHERE codigo_orden = ?";
    private static final String UPDATE_MICROFILM =
            "UPDATE microfilm SET formato = ?, indexacion = ? WHERE codigo_orden = ?";

    // Los registros de escaneo/microfilm se borran solos (ON DELETE CASCADE).
    private static final String DELETE_ORDEN =
            "DELETE FROM orden_digitalizacion WHERE codigo = ?";

    private static final String SELECT_CONTEO =
            "SELECT codigo_organizacion, COUNT(*) AS total "
                    + "FROM orden_digitalizacion GROUP BY codigo_organizacion";

    // ---------------------------------------------------------------- INSERT

    @Override
    public void insertar(OrdenDigitalizacion orden) throws PersistenciaException {
        try (Connection con = ConexionBD.abrir()) {
            try {
                con.setAutoCommit(false);
                try (PreparedStatement ps = con.prepareStatement(INSERT_ORDEN)) {
                    ps.setString(1, orden.getCodigo());
                    ps.setString(2, orden.getDescripcion());
                    ps.setInt(3, orden.getCantidadLotes());
                    ps.setString(4, orden.getEstado().getTexto());
                    ps.setString(5, orden.getTipo());
                    ps.setString(6, orden.getOrganizacion().getCodigo());
                    verificarUnaFila(ps.executeUpdate(), "registrar la solicitud");
                }
                insertarSubtipo(con, orden);
                con.commit();
            } catch (SQLException | PersistenciaException e) {
                revertir(con);
                throw e;
            }
        } catch (SQLException e) {
            throw traducir(e, "registrar la solicitud");
        }
    }

    private void insertarSubtipo(Connection con, OrdenDigitalizacion orden)
            throws SQLException, PersistenciaException {
        if (orden instanceof Escaneo escaneo) {
            try (PreparedStatement ps = con.prepareStatement(INSERT_ESCANEO)) {
                ps.setString(1, escaneo.getCodigo());
                ps.setInt(2, escaneo.getPaginas());
                ps.setString(3, escaneo.getResolucion().getTexto());
                verificarUnaFila(ps.executeUpdate(), "registrar los datos del escaneo");
            }
        } else if (orden instanceof Microfilm microfilm) {
            try (PreparedStatement ps = con.prepareStatement(INSERT_MICROFILM)) {
                ps.setString(1, microfilm.getCodigo());
                ps.setString(2, microfilm.getFormato().getTexto());
                ps.setString(3, microfilm.getIndexacion().getTexto());
                verificarUnaFila(ps.executeUpdate(), "registrar los datos del microfilm");
            }
        } else {
            throw new PersistenciaException("Tipo de solicitud no soportado: " + orden.getTipo());
        }
    }

    // ---------------------------------------------------------------- UPDATE

    @Override
    public void actualizar(OrdenDigitalizacion orden) throws PersistenciaException {
        try (Connection con = ConexionBD.abrir()) {
            try {
                con.setAutoCommit(false);
                try (PreparedStatement ps = con.prepareStatement(UPDATE_ORDEN)) {
                    ps.setString(1, orden.getDescripcion());
                    ps.setInt(2, orden.getCantidadLotes());
                    ps.setString(3, orden.getEstado().getTexto());
                    ps.setString(4, orden.getOrganizacion().getCodigo());
                    ps.setString(5, orden.getCodigo());
                    verificarUnaFila(ps.executeUpdate(), "actualizar la solicitud");
                }
                actualizarSubtipo(con, orden);
                con.commit();
            } catch (SQLException | PersistenciaException e) {
                revertir(con);
                throw e;
            }
        } catch (SQLException e) {
            throw traducir(e, "actualizar la solicitud");
        }
    }

    private void actualizarSubtipo(Connection con, OrdenDigitalizacion orden)
            throws SQLException, PersistenciaException {
        if (orden instanceof Escaneo escaneo) {
            try (PreparedStatement ps = con.prepareStatement(UPDATE_ESCANEO)) {
                ps.setInt(1, escaneo.getPaginas());
                ps.setString(2, escaneo.getResolucion().getTexto());
                ps.setString(3, escaneo.getCodigo());
                verificarUnaFila(ps.executeUpdate(), "actualizar los datos del escaneo");
            }
        } else if (orden instanceof Microfilm microfilm) {
            try (PreparedStatement ps = con.prepareStatement(UPDATE_MICROFILM)) {
                ps.setString(1, microfilm.getFormato().getTexto());
                ps.setString(2, microfilm.getIndexacion().getTexto());
                ps.setString(3, microfilm.getCodigo());
                verificarUnaFila(ps.executeUpdate(), "actualizar los datos del microfilm");
            }
        } else {
            throw new PersistenciaException("Tipo de solicitud no soportado: " + orden.getTipo());
        }
    }

    // ---------------------------------------------------------------- DELETE

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.abrir();
             PreparedStatement ps = con.prepareStatement(DELETE_ORDEN)) {
            ps.setString(1, codigo);
            verificarUnaFila(ps.executeUpdate(), "eliminar la solicitud");
        } catch (SQLException e) {
            throw traducir(e, "eliminar la solicitud");
        }
    }

    // ---------------------------------------------------------------- SELECT

    @Override
    public Optional<OrdenDigitalizacion> buscarPorCodigo(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.abrir();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "WHERE o.codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw traducir(e, "buscar la solicitud");
        }
    }

    @Override
    public List<OrdenDigitalizacion> listarTodas() throws PersistenciaException {
        List<OrdenDigitalizacion> lista = new ArrayList<>();
        try (Connection con = ConexionBD.abrir();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "ORDER BY o.codigo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw traducir(e, "listar las solicitudes");
        }
        return lista;
    }

    @Override
    public Map<String, Integer> contarPorOrganizacion() throws PersistenciaException {
        Map<String, Integer> conteo = new HashMap<>();
        try (Connection con = ConexionBD.abrir();
             PreparedStatement ps = con.prepareStatement(SELECT_CONTEO);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                conteo.put(rs.getString("codigo_organizacion"), rs.getInt("total"));
            }
        } catch (SQLException e) {
            throw traducir(e, "contar las solicitudes por organización");
        }
        return conteo;
    }

    // ---------------------------------------------------------------- Apoyo

    /** Convierte una fila en el subtipo correcto (Escaneo o Microfilm). */
    private OrdenDigitalizacion mapear(ResultSet rs) throws SQLException, PersistenciaException {
        try {
            Organizacion organizacion = new Organizacion(
                    rs.getString("codigo_organizacion"),
                    rs.getString("nombre_org"),
                    rs.getString("correo_org"));
            String codigo = rs.getString("codigo");
            String descripcion = rs.getString("descripcion");
            int lotes = rs.getInt("cantidad_lotes");
            OrdenDigitalizacion.Estado estado = OrdenDigitalizacion.Estado.desdeTexto(rs.getString("estado"));
            String tipo = rs.getString("tipo");

            if ("Escaneo".equals(tipo)) {
                return new Escaneo(codigo, descripcion, lotes, estado, organizacion,
                        rs.getInt("paginas"),
                        Escaneo.Resolucion.desdeTexto(rs.getString("resolucion")));
            } else if ("Microfilm".equals(tipo)) {
                return new Microfilm(codigo, descripcion, lotes, estado, organizacion,
                        Microfilm.Formato.desdeTexto(rs.getString("formato")),
                        Microfilm.Indexacion.desdeTexto(rs.getString("indexacion")));
            }
            throw new PersistenciaException("Tipo de solicitud desconocido en la base de datos: " + tipo);
        } catch (ValidacionException e) {
            throw new PersistenciaException("Hay una solicitud con datos inválidos en la base de datos: "
                    + e.getMessage(), e);
        }
    }

    /** Verifica filas afectadas: si no es exactamente una, la operación no se considera exitosa. */
    private void verificarUnaFila(int filas, String accion) throws PersistenciaException {
        if (filas != 1) {
            throw new PersistenciaException("No se pudo " + accion + ": no se afectó el registro esperado.");
        }
    }

    private void revertir(Connection con) {
        try {
            con.rollback();
        } catch (SQLException e) {
            // Sin acción: la conexión se cierra a continuación y la BD descarta la transacción.
        }
    }

    private PersistenciaException traducir(SQLException e, String accion) {
        if (e.getErrorCode() == 1062) {
            return new PersistenciaException("Ya existe una solicitud con ese código.", e);
        }
        if (e.getErrorCode() == 1452) {
            return new PersistenciaException("La organización indicada no existe en la base de datos.", e);
        }
        return new PersistenciaException("Error de base de datos al " + accion + ".", e);
    }
}
