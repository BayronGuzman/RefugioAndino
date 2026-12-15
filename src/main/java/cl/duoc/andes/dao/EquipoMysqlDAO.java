package cl.duoc.andes.dao;

import cl.duoc.andes.conexion.ConexionBD;
import cl.duoc.andes.model.Carpa;
import cl.duoc.andes.model.Cliente;
import cl.duoc.andes.model.Equipo;
import cl.duoc.andes.model.Higienizable;
import cl.duoc.andes.model.Mochila;
import cl.duoc.andes.model.SacoDormir;

import java.sql.*;

import java.util.ArrayList;
import java.util.List;

public class EquipoMysqlDAO implements EquipoDAO {

    private static final String sql =
            "SELECT e.*, t.descripcion AS tipo, c.id AS c_id, c.rut, c.nombre_completo, c.telefono "
            + "FROM equipo e "
            + "JOIN tipo_equipo t ON t.id_tipo = e.id_tipo "
            + "JOIN cliente c ON c.id = e.id_cliente ";

    @Override
    public List<Equipo> obtenerTodos() throws PersistenciaException {
        List<Equipo> equipos = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql + "ORDER BY e.codigo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                equipos.add(leerEquipo(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo leer los equipos: " + e.getMessage(), e);
        }
        return equipos;
    }

    @Override
    public Equipo obtenerPorId(int id) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql + "WHERE e.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leerEquipo(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo leer el equipo: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Equipo equipo) throws PersistenciaException {
        String sql = "INSERT INTO equipo (id_tipo, codigo, marca, dias_arriendo, estado, id_cliente, "
                + "personas, temporada, confort, relleno, litros, uso, higienizado) "
                + "VALUES ((SELECT id_tipo FROM tipo_equipo WHERE descripcion = ?), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, equipo.getTipo());
            ps.setString(2, equipo.getCodigo());
            asignarDatos(ps, equipo, 3);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new PersistenciaException("No se ha encontrado ningun equipo.");
                }
                equipo.setId(claves.getInt(1));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el equipo: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Equipo equipo) throws PersistenciaException {
        String sql = "UPDATE equipo SET marca = ?, dias_arriendo = ?, estado = ?, id_cliente = ?, "
                + "personas = ?, temporada = ?, confort = ?, relleno = ?, litros = ?, uso = ?, higienizado = ? "
                + "WHERE id = ?";
        try (Connection conexion = ConexionBD.getConnection(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            asignarDatos(ps, equipo, 1);
            ps.setInt(12, equipo.getId());
            if(ps.executeUpdate() == 0){
                throw new PersistenciaException("No se ha encontrado ningun equipo.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el equipo: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM equipo WHERE id = ?";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el equipo a eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el equipo: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        return contar("SELECT COUNT(*) FROM equipo WHERE codigo = ?", codigo) > 0;
    }

    @Override
    public int contarPorCliente(int idCliente) throws PersistenciaException {
        return contar("SELECT COUNT(*) FROM equipo WHERE id_cliente = ?", idCliente);
    }

    @Override
    public int contarPorTipoExceptoEstado(String tipo, String estado) throws PersistenciaException {
        return contar("SELECT COUNT(*) FROM equipo e JOIN tipo_equipo t ON t.id_tipo = e.id_tipo "
                + "WHERE t.descripcion = ? AND e.estado <> ?", tipo, estado);
    }

    private void asignarDatos(PreparedStatement ps, Equipo equipo, int inicio) throws SQLException {
        int i = inicio;
        ps.setString(i++, equipo.getMarca());
        ps.setInt(i++, equipo.getDiasArriendo());
        ps.setString(i++, equipo.getEstado());
        ps.setInt(i++, equipo.getCliente().getId());

        Integer personas = null;
        String temporada = null;
        Integer confort = null;
        String relleno = null;
        Integer litros = null;
        String uso = null;
        Boolean higienizado = null;

        if (equipo instanceof Carpa carpa) {
            personas = carpa.getPersonas();
            temporada = carpa.getTemporada();
        } else if (equipo instanceof SacoDormir saco) {
            confort = saco.getConfort();
            relleno = saco.getRelleno();
        } else if (equipo instanceof Mochila mochila) {
            litros = mochila.getLitros();
            uso = mochila.getUso();
        }
        if (equipo instanceof Higienizable h) {
            higienizado = h.isHigienizado();
        }
        ps.setObject(i++, personas, Types.INTEGER);
        ps.setObject(i++, temporada, Types.VARCHAR);
        ps.setObject(i++, confort, Types.INTEGER);
        ps.setObject(i++, relleno, Types.VARCHAR);
        ps.setObject(i++, litros, Types.INTEGER);
        ps.setObject(i++, uso, Types.VARCHAR);
        ps.setObject(i, higienizado, Types.BOOLEAN);
    }

    private int contar(String sql, Object... parametros) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar la base de datos: " + e.getMessage(), e);
        }
    }
    
    private Equipo leerEquipo(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre_completo"), rs.getString("telefono"));
        cliente.setId(rs.getInt("c_id"));

        String tipo = rs.getString("tipo");
        String codigo = rs.getString("codigo");
        String marca = rs.getString("marca");
        int dias = rs.getInt("dias_arriendo");

        Equipo equipo;
        if (Carpa.TIPO.equals(tipo)) {
            Carpa carpa = new Carpa(codigo, marca, dias, cliente, rs.getInt("personas"), rs.getString("temporada"));
            carpa.setHigienizado(rs.getBoolean("higienizado"));
            equipo = carpa;
        } else if (SacoDormir.TIPO.equals(tipo)) {
            SacoDormir saco = new SacoDormir(codigo, marca, dias, cliente, rs.getInt("confort"), rs.getString("relleno"));
            saco.setHigienizado(rs.getBoolean("higienizado"));
            equipo = saco;
        } else {
            equipo = new Mochila(codigo, marca, dias, cliente, rs.getInt("litros"), rs.getString("uso"));
        }
        equipo.setEstado(rs.getString("estado"));
        equipo.setId(rs.getInt("id"));
        return equipo;
    }
}
