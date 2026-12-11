package org.example;

import org.example.data.DriverManagerProvider;
import org.example.data.FileManager;
import org.example.services.JdbcService;

import java.nio.file.Path;

/**
 * Punto de entrada: prepara la base de datos vacía y prueba las historias en orden.
 */
public class Main {

    private static final Path INIT_SQL = Path.of("src/main/resources/init.sql");

    /**
     * Ejecuta la aplicación.
     *
     * @param args argumentos de la línea de comandos (no se usan).
     */
    public static void main(String[] args) {
        FileManager fileManager = new FileManager();
        JdbcService jdbcService = new JdbcService(new DriverManagerProvider(), fileManager);

        jdbcService.ejecutarScript(INIT_SQL);
        System.out.println("Base de datos taller_clientes inicializada");
    }
}
