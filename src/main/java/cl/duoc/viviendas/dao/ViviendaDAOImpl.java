package cl.duoc.viviendas.dao;

import cl.duoc.viviendas.conexion.ConexionBD;
import cl.duoc.viviendas.model.Vivienda;
import cl.duoc.viviendas.model.Departamento;
import cl.duoc.viviendas.model.Casa;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ViviendaDAOImpl implements ViviendaDAO {

    @Override
    public List<Vivienda> obtenerTodos() throws PersistenciaException {

        List<Vivienda> viviendas = new ArrayList<>();

        String sql = "SELECT * FROM vivienda ORDER BY id";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Vivienda vivienda;

                if (rs.getInt("id_tipo") == 1) {

                    vivienda = new Departamento(
                            rs.getString("codigo"),
                            rs.getDouble("superficie"),
                            rs.getInt("habitaciones"),
                            rs.getInt("piso"),
                            rs.getInt("gasto_comun_al_dia") == 1,
                            rs.getInt("estacionamiento") == 1
                    );

                } else if (rs.getInt("id_tipo") == 2) {

                    vivienda = new Casa(
                            rs.getString("codigo"),
                            rs.getDouble("superficie"),
                            rs.getInt("habitaciones"),
                            rs.getInt("patio") == 1
                    );

                } else {
                    throw new PersistenciaException(
                            "Tipo de vivienda desconocido.");
                }

                vivienda.setId(rs.getInt("id"));
                viviendas.add(vivienda);
            }

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException(
                    "No se pudieron obtener las viviendas.", e);
        }

        return viviendas;
    }

    @Override
    public void insertar(Vivienda vivienda) throws PersistenciaException {

        String sql = """
                INSERT INTO vivienda
                (id_tipo, codigo, superficie, habitaciones,
                piso, gasto_comun_al_dia, estacionamiento, patio)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            asignarParametros(ps, vivienda);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo insertar la vivienda.", e);
        }
    }

    @Override
    public void actualizar(Vivienda vivienda) throws PersistenciaException {

        String sql = """
                UPDATE vivienda SET
                id_tipo = ?, codigo = ?, superficie = ?,
                habitaciones = ?, piso = ?,
                gasto_comun_al_dia = ?, estacionamiento = ?,
                patio = ?
                WHERE id = ?
                """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            asignarParametros(ps, vivienda);
            ps.setInt(9, vivienda.getId());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(
                        "No se encontro la vivienda para actualizar.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo actualizar la vivienda.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {

        String sql = "DELETE FROM vivienda WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(
                        "No se encontro la vivienda para eliminar.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo eliminar la vivienda.", e);
        }
    }

    private void asignarParametros(
            PreparedStatement ps, Vivienda vivienda)
            throws SQLException, PersistenciaException {

        ps.setString(2, vivienda.getCodigo());
        ps.setDouble(3, vivienda.getSuperficie());
        ps.setInt(4, vivienda.getHabitaciones());

        if (vivienda instanceof Departamento departamento) {

            ps.setInt(1, 1);
            ps.setInt(5, departamento.getPiso());
            ps.setInt(6, departamento.isGastoComunAlDia() ? 1 : 0);
            ps.setInt(7, departamento.isEstacionamiento() ? 1 : 0);
            ps.setNull(8, Types.NUMERIC);

        } else if (vivienda instanceof Casa casa) {

            ps.setInt(1, 2);
            ps.setNull(5, Types.NUMERIC);
            ps.setNull(6, Types.NUMERIC);
            ps.setNull(7, Types.NUMERIC);
            ps.setInt(8, casa.isPatio() ? 1 : 0);

        } else {

            throw new PersistenciaException(
                    "Tipo de vivienda no valido.");
        }
    }
}