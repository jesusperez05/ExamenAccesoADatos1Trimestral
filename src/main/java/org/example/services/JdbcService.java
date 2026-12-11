package org.example.services;

import lombok.RequiredArgsConstructor;
import org.example.data.DriverManagerProvider;
import org.example.data.FileManager;
import org.example.models.Cita;
import org.example.models.Cliente;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a la base de datos mediante JDBC: ejecución de scripts SQL e importación de clientes.
 */
@RequiredArgsConstructor
public class JdbcService {

    private final DriverManagerProvider driverManagerProvider;
    private final FileManager fileManager;

    /**
     * Ejecuta una a una todas las sentencias de un script SQL separadas por {@code ;}.
     *
     * @param script ruta del fichero SQL.
     * @throws IllegalStateException si falla alguna sentencia.
     */
    public void ejecutarScript(Path script) {
        String[] sentencias = fileManager.leerTexto(script).split(";");
        try (Connection conexion = driverManagerProvider.obtenerConexion()) {
            for (String sentencia : sentencias) {
                if (!sentencia.isBlank()) {
                    try (PreparedStatement pst = conexion.prepareStatement(sentencia)) {
                        pst.execute();
                    }
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al ejecutar el script " + script, e);
        }
    }

    /**
     * Importa los clientes a la base de datos junto con sus citas, insertando solo los que
     * no existían (mismo nombre y misma persona de contacto). Todo se hace en una única
     * transacción: si algo falla, no se guarda nada.
     *
     * @param clientes clientes leídos del JSON.
     * @return número de clientes insertados.
     * @throws IllegalStateException si falla el acceso a la base de datos.
     */
    public Integer importarCliente(List<Cliente> clientes) {
        try (Connection conexion = driverManagerProvider.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                Integer insertados = insertarClientesNuevos(conexion, clientes);
                conexion.commit();
                return insertados;
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al importar los clientes", e);
        }
    }

    /**
     * Registra una cita para un cliente existente y actualiza su última cita con la fecha
     * de la nueva cita. Las dos operaciones se hacen en una transacción: o se guardan las dos o ninguna.
     *
     * @param clienteId id del cliente.
     * @param cita      cita que se registra.
     * @return {@code true} si se registró; {@code false} si el cliente no existe.
     * @throws IllegalStateException si falla el acceso a la base de datos.
     */
    public Boolean registrarCita(Integer clienteId, Cita cita) {
        try (Connection conexion = driverManagerProvider.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                Boolean clienteExiste = actualizarUltimaCita(conexion, clienteId, cita.getFecha()) > 0;
                if (clienteExiste) {
                    insertarCita(conexion, cita, clienteId);
                    conexion.commit();
                } else {
                    conexion.rollback();
                }
                return clienteExiste;
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al registrar la cita", e);
        }
    }

    /**
     * Calcula el importe total facturado por cada cliente, identificado por su id.
     *
     * @return una línea por cliente con su id y su total; vacía si no hay citas.
     * @throws IllegalStateException si falla el acceso a la base de datos.
     */
    public List<String> facturacionPorCliente() {
        List<String> lineas = new ArrayList<>();
        String sql = """
                SELECT cliente_id, SUM(importe) AS total
                FROM cita
                GROUP BY cliente_id
                ORDER BY cliente_id
                """;
        try (Connection conexion = driverManagerProvider.obtenerConexion();
             PreparedStatement pst = conexion.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                lineas.add("Cliente " + rs.getInt("cliente_id") + ": " + rs.getBigDecimal("total") + " €");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al calcular la facturación por cliente", e);
        }
        return lineas;
    }

    private Integer actualizarUltimaCita(Connection conexion, Integer clienteId, LocalDate fecha) throws SQLException {
        String sql = "UPDATE cliente SET ultima_cita = ? WHERE id = ?";
        try (PreparedStatement pst = conexion.prepareStatement(sql)) {
            pst.setObject(1, fecha);
            pst.setInt(2, clienteId);
            return pst.executeUpdate();
        }
    }

    private Integer insertarClientesNuevos(Connection conexion, List<Cliente> clientes) throws SQLException {
        int insertados = 0;
        for (Cliente cliente : clientes) {
            if (!existeCliente(conexion, cliente)) {
                Integer clienteId = insertarCliente(conexion, cliente);
                for (Cita cita : cliente.getCitas()) {
                    insertarCita(conexion, cita, clienteId);
                }
                insertados++;
            }
        }
        return insertados;
    }

    private Boolean existeCliente(Connection conexion, Cliente cliente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM cliente WHERE nombre = ? AND persona_contacto = ?";
        try (PreparedStatement pst = conexion.prepareStatement(sql)) {
            pst.setString(1, cliente.getNombre());
            pst.setString(2, cliente.getPersonaContacto());
            try (ResultSet rs = pst.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private Integer insertarCliente(Connection conexion, Cliente cliente) throws SQLException {
        String sql = """
                INSERT INTO cliente (nombre, tipo, fecha_alta, persona_contacto, telefono_contato)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement pst = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, cliente.getNombre());
            pst.setString(2, cliente.getTipo());
            pst.setObject(3, cliente.getFechaAlta());
            pst.setString(4, cliente.getPersonaContacto());
            pst.setString(5, cliente.getTelefonoContacto());
            pst.executeUpdate();
            try (ResultSet rs = pst.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private void insertarCita(Connection conexion, Cita cita, Integer clienteId) throws SQLException {
        String sql = "INSERT INTO cita (fecha, motivo, importe, cliente_id) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pst = conexion.prepareStatement(sql)) {
            pst.setObject(1, cita.getFecha());
            pst.setString(2, cita.getMotivo());
            pst.setBigDecimal(3, cita.getImporte());
            pst.setInt(4, clienteId);
            pst.executeUpdate();
        }
    }
}
