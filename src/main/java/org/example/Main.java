package org.example;

import org.example.data.DriverManagerProvider;
import org.example.data.FileManager;
import org.example.models.Cliente;
import org.example.services.FicherosService;
import org.example.services.JdbcService;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.util.List;

/**
 * Punto de entrada: prepara la base de datos vacía y prueba las historias en orden.
 */
public class Main {

    private static final Path INIT_SQL = Path.of("src/main/resources/init.sql");
    private static final Path CLIENTES_JSON = Path.of("src/main/resources/clientes.json");

    /**
     * Ejecuta la aplicación.
     *
     * @param args argumentos de la línea de comandos (no se usan).
     */
    public static void main(String[] args) {
        FileManager fileManager = new FileManager();
        JdbcService jdbcService = new JdbcService(new DriverManagerProvider(), fileManager);
        FicherosService ficherosService = new FicherosService(fileManager, new ObjectMapper());

        jdbcService.ejecutarScript(INIT_SQL);
        System.out.println("Base de datos taller_clientes inicializada");

        System.out.println("\n--- H1 leerClientes ---");
        List<Cliente> clientes = ficherosService.leerClientes(CLIENTES_JSON);
        clientes.forEach(cliente -> System.out.println(cliente + " -> citas: " + cliente.getCitas()));
        System.out.println("Clientes leídos: " + clientes.size());
    }
}
