package org.example.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Proporciona conexiones JDBC al servidor MySQL.
 *
 * <p>Se conecta al servidor sin base de datos concreta, porque el script
 * {@code init.sql} es el que la crea. Las credenciales se leen de las variables
 * de entorno {@code DB_USER} y {@code DB_PASSWORD}.</p>
 */
public class DriverManagerProvider {

    private static final String URL = "jdbc:mysql://localhost:3307/";

    private final String usuario;
    private final String contrasena;

    /**
     * Crea el proveedor leyendo las credenciales de las variables de entorno.
     *
     * @throws IllegalStateException si falta alguna variable de entorno.
     */
    public DriverManagerProvider() {
        this.usuario = leerVariable("DB_USER");
        this.contrasena = leerVariable("DB_PASSWORD");
    }

    /**
     * Abre una nueva conexión con el servidor MySQL.
     *
     * @return conexión abierta; debe cerrarse con try-with-resources.
     * @throws SQLException si no se puede conectar.
     */
    public Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, usuario, contrasena);
    }

    private String leerVariable(String nombre) {
        return Optional.ofNullable(System.getenv(nombre))
                .orElseThrow(() -> new IllegalStateException("Falta la variable de entorno " + nombre));
    }
}
