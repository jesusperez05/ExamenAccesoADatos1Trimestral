package org.example;

import org.example.data.DriverManagerProvider;
import org.example.data.FileManager;
import org.example.models.Cita;
import org.example.models.Cliente;
import org.example.repository.CitaRepository;
import org.example.repository.ClienteRepository;
import org.example.services.FicherosService;
import org.example.services.HibernateService;
import org.example.services.JdbcService;
import org.hibernate.SessionFactory;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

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

        System.out.println("\n--- H2 generarAgenda ---");
        generarYMostrarAgenda(ficherosService, fileManager, clientes, LocalDate.parse("2025-03-25"));
        generarYMostrarAgenda(ficherosService, fileManager, clientes, LocalDate.parse("2025-03-05"));

        System.out.println("\n--- H3 importarCliente ---");
        System.out.println("Primera importación. Clientes insertados: " + jdbcService.importarCliente(clientes));
        System.out.println("Segunda importación. Clientes insertados: " + jdbcService.importarCliente(clientes));

        System.out.println("\n--- H4 registrarCita ---");
        Cita citaClienteExistente = Cita.builder()
                .fecha(LocalDate.parse("2025-04-10"))
                .motivo("Cambio de aceite")
                .importe(new BigDecimal("60.00"))
                .build();
        Cita citaClienteInexistente = Cita.builder()
                .fecha(LocalDate.parse("2025-04-11"))
                .motivo("Cambio de ruedas")
                .importe(new BigDecimal("200.00"))
                .build();
        System.out.println("Cita para el cliente 1 registrada: " + jdbcService.registrarCita(1, citaClienteExistente));
        System.out.println("Cita para el cliente 99 registrada: " + jdbcService.registrarCita(99, citaClienteInexistente));

        System.out.println("\n--- H5 facturacionPorCliente ---");
        for (String linea : jdbcService.facturacionPorCliente()) {
            System.out.println(linea);
        }

        SessionFactory sessionFactory = SessionFactoryProvider.obtenerSessionFactory();
        HibernateService hibernateService = new HibernateService(sessionFactory,
                new ClienteRepository(sessionFactory), new CitaRepository(sessionFactory));

        System.out.println("\n--- H6 guardarClienteConCitas ---");
        Cliente clienteNuevo = Cliente.builder()
                .nombre("Hermanos Pardo")
                .tipo("Empresa")
                .fechaAlta(LocalDate.parse("2025-03-01"))
                .personaContacto("Luis Pardo")
                .build();
        clienteNuevo.agregarCita(Cita.builder()
                .fecha(LocalDate.parse("2025-03-05"))
                .motivo("Cambio de aceite")
                .importe(new BigDecimal("45.00"))
                .build());
        Cliente clienteGuardado = hibernateService.guardarClienteConCitas(clienteNuevo);
        System.out.println("Cliente guardado: " + clienteGuardado);
        System.out.println("Citas guardadas: " + clienteGuardado.getCitas());

        System.out.println("\n--- H7 buscarFichaCompleta ---");
        mostrarFichaCompleta(hibernateService, 1);
        mostrarFichaCompleta(hibernateService, 99);

        System.out.println("\n--- H8 moverCita ---");
        System.out.println("Cita 2 movida al cliente 2: " + hibernateService.moverCita(2, 2));
        mostrarFichaCompleta(hibernateService, 1);
        mostrarFichaCompleta(hibernateService, 2);
        System.out.println("Cita 99 movida al cliente 2: " + hibernateService.moverCita(99, 2));

        System.out.println("\n--- H9 citasCaras ---");
        mostrarCitasCaras(hibernateService, new BigDecimal("50"));
        mostrarCitasCaras(hibernateService, new BigDecimal("500"));

        SessionFactoryProvider.cerrar();
    }

    private static void mostrarCitasCaras(HibernateService hibernateService, BigDecimal importeMinimo) {
        List<Cita> citas = hibernateService.citasCaras(importeMinimo);
        System.out.println("Citas por encima de " + importeMinimo + " €:");
        if (citas.isEmpty()) {
            System.out.println("  No hay citas por encima de " + importeMinimo + " €");
        }
        for (Cita cita : citas) {
            System.out.println("  " + cita.getFecha() + " - " + cita.getMotivo() + " - " + cita.getImporte() + " € - "
                    + cita.getCliente().getNombre() + " (" + cita.getCliente().getPersonaContacto() + ")");
        }
    }

    private static void mostrarFichaCompleta(HibernateService hibernateService, Integer clienteId) {
        Optional<Cliente> ficha = hibernateService.buscarFichaCompleta(clienteId);
        if (ficha.isPresent()) {
            Cliente cliente = ficha.get();
            System.out.println("Ficha: " + cliente);
            for (Cita cita : cliente.getCitas()) {
                System.out.println("  " + cita);
            }
        } else {
            System.out.println("No existe el cliente " + clienteId);
        }
    }

    private static void generarYMostrarAgenda(FicherosService ficherosService, FileManager fileManager,
                                              List<Cliente> clientes, LocalDate fecha) {
        Path destino = Path.of("agenda_" + fecha + ".txt");
        ficherosService.generarAgenda(clientes, fecha, destino);
        System.out.println("Generado " + destino + ":");
        System.out.println(fileManager.leerTexto(destino));
    }
}
