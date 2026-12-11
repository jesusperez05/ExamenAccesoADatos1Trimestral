package org.example.services;

import lombok.RequiredArgsConstructor;
import org.example.data.DriverManagerProvider;
import org.example.data.FileManager;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Ejecuta scripts SQL (por ejemplo {@code init.sql} y {@code data.sql}) mediante JDBC.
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
        try (Connection conexion = driverManagerProvider.obtenerConexion();
             Statement statement = conexion.createStatement()) {
            for (String sentencia : sentencias) {
                if (!sentencia.isBlank()) {
                    statement.execute(sentencia);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al ejecutar el script " + script, e);
        }
    }
}
