package duoc.cl.archivoseguro.dao;

import duoc.cl.archivoseguro.exception.PersistenciaException;
import duoc.cl.archivoseguro.exception.ValidacionException;
import duoc.cl.archivoseguro.model.Organizacion;
import duoc.cl.archivoseguro.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementación JDBC de OrganizacionDAO. Todo el SQL usa PreparedStatement. */
public class OrganizacionDAOImpl implements OrganizacionDAO {

    private static final String INSERT =
            "INSERT INTO organizacion (codigo, nombre, correo) VALUES (?, ?, ?)";
    private static final String SELECT_POR_CODIGO =
            "SELECT codigo, nombre, correo FROM organizacion WHERE codigo = ?";
    private static final String SELECT_TODAS =
            "SELECT codigo, nombre, correo FROM organizacion ORDER BY nombre";

    @Override
    public void insertar(Organizacion organizacion) throws PersistenciaException {
        try (Connection con = ConexionBD.abrir();
             PreparedStatement ps = con.prepareStatement(INSERT)) {
            ps.setString(1, organizacion.getCodigo());
            ps.setString(2, organizacion.getNombre());
            ps.setString(3, organizacion.getCorreo());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo registrar la organización.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe una organización con ese código.", e);
            }
            throw new PersistenciaException("Error de base de datos al registrar la organización.", e);
        }
    }

    @Override
    public Optional<Organizacion> buscarPorCodigo(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.abrir();
             PreparedStatement ps = con.prepareStatement(SELECT_POR_CODIGO)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error de base de datos al buscar la organización.", e);
        }
    }

    @Override
    public List<Organizacion> listarTodas() throws PersistenciaException {
        List<Organizacion> lista = new ArrayList<>();
        try (Connection con = ConexionBD.abrir();
             PreparedStatement ps = con.prepareStatement(SELECT_TODAS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error de base de datos al listar las organizaciones.", e);
        }
        return lista;
    }

    private Organizacion mapear(ResultSet rs) throws SQLException, PersistenciaException {
        try {
            return new Organizacion(rs.getString("codigo"), rs.getString("nombre"), rs.getString("correo"));
        } catch (ValidacionException e) {
            throw new PersistenciaException("Hay una organización con datos inválidos en la base de datos: "
                    + e.getMessage(), e);
        }
    }
}
