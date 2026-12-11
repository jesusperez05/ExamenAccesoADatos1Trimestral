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

        List<Cliente> clientes = probarH1(ficherosService);
        probarH2(ficherosService, fileManager, clientes);
        probarH3(jdbcService, clientes);
        probarH4(jdbcService);
        probarH5(jdbcService);

        SessionFactory sessionFactory = SessionFactoryProvider.obtenerSessionFactory();
        HibernateService hibernateService = new HibernateService(sessionFactory,
                new ClienteRepository(sessionFactory), new CitaRepository(sessionFactory));

        probarH6(hibernateService);
        probarH7(hibernateService);
        probarH8(hibernateService);
        probarH9(hibernateService);

        SessionFactoryProvider.cerrar();
    }

    private static List<Cliente> probarH1(FicherosService ficherosService) {
        System.out.println("\n--- H1 leerClientes ---");
        List<Cliente> clientes = ficherosService.leerClientes(CLIENTES_JSON);
        for (Cliente cliente : clientes) {
            System.out.println(cliente + " -> citas: " + cliente.getCitas());
        }
        System.out.println("Clientes leídos: " + clientes.size());
        return clientes;
    }

    private static void probarH2(FicherosService ficherosService, FileManager fileManager, List<Cliente> clientes) {
        System.out.println("\n--- H2 generarAgenda ---");
        Path agendaConCitas = Path.of("agenda_2025-03-25.txt");
        Path agendaSinCitas = Path.of("agenda_2025-03-05.txt");
        ficherosService.generarAgenda(clientes, LocalDate.parse("2025-03-25"), agendaConCitas);
        ficherosService.generarAgenda(clientes, LocalDate.parse("2025-03-05"), agendaSinCitas);
        System.out.println(fileManager.leerTexto(agendaConCitas));
        System.out.println(fileManager.leerTexto(agendaSinCitas));
    }

    private static void probarH3(JdbcService jdbcService, List<Cliente> clientes) {
        System.out.println("\n--- H3 importarCliente ---");
        System.out.println("Primera importación. Clientes insertados: " + jdbcService.importarCliente(clientes));
        System.out.println("Segunda importación. Clientes insertados: " + jdbcService.importarCliente(clientes));
    }

    private static void probarH4(JdbcService jdbcService) {
        System.out.println("\n--- H4 registrarCita ---");
        Cita cita = Cita.builder()
                .fecha(LocalDate.parse("2025-04-10"))
                .motivo("Cambio de aceite")
                .importe(new BigDecimal("60.00"))
                .build();
        System.out.println("Cita para el cliente 1 registrada: " + jdbcService.registrarCita(1, cita));
        System.out.println("Cita para el cliente 99 registrada: " + jdbcService.registrarCita(99, cita));
    }

    private static void probarH5(JdbcService jdbcService) {
        System.out.println("\n--- H5 facturacionPorCliente ---");
        for (String linea : jdbcService.facturacionPorCliente()) {
            System.out.println(linea);
        }
    }

    private static void probarH6(HibernateService hibernateService) {
        System.out.println("\n--- H6 guardarClienteConCitas ---");
        Cliente cliente = Cliente.builder()
                .nombre("Hermanos Pardo")
                .tipo("Empresa")
                .fechaAlta(LocalDate.parse("2025-03-01"))
                .personaContacto("Luis Pardo")
                .build();
        cliente.agregarCita(Cita.builder()
                .fecha(LocalDate.parse("2025-03-05"))
                .motivo("Cambio de aceite")
                .importe(new BigDecimal("45.00"))
                .build());
        Cliente guardado = hibernateService.guardarClienteConCitas(cliente);
        System.out.println("Cliente guardado: " + guardado);
        System.out.println("Citas guardadas: " + guardado.getCitas());
    }

    private static void probarH7(HibernateService hibernateService) {
        System.out.println("\n--- H7 buscarFichaCompleta ---");
        Optional<Cliente> ficha = hibernateService.buscarFichaCompleta(1);
        if (ficha.isPresent()) {
            System.out.println("Ficha: " + ficha.get());
            for (Cita cita : ficha.get().getCitas()) {
                System.out.println("  " + cita);
            }
        }
        System.out.println("¿Existe el cliente 99? " + hibernateService.buscarFichaCompleta(99).isPresent());
    }

    private static void probarH8(HibernateService hibernateService) {
        System.out.println("\n--- H8 moverCita ---");
        System.out.println("Cita 2 movida al cliente 2: " + hibernateService.moverCita(2, 2));
        Optional<Cliente> origen = hibernateService.buscarFichaCompleta(1);
        Optional<Cliente> destino = hibernateService.buscarFichaCompleta(2);
        if (origen.isPresent() && destino.isPresent()) {
            System.out.println("Citas del cliente 1: " + origen.get().getCitas());
            System.out.println("Citas del cliente 2: " + destino.get().getCitas());
        }
        System.out.println("Cita 99 movida al cliente 2: " + hibernateService.moverCita(99, 2));
    }

    private static void probarH9(HibernateService hibernateService) {
        System.out.println("\n--- H9 citasCaras ---");
        List<Cita> citas = hibernateService.citasCaras(new BigDecimal("50"));
        for (Cita cita : citas) {
            System.out.println(cita.getFecha() + " - " + cita.getMotivo() + " - " + cita.getImporte() + " € - "
                    + cita.getCliente().getNombre() + " (" + cita.getCliente().getPersonaContacto() + ")");
        }
        System.out.println("Citas por encima de 500 €: " + hibernateService.citasCaras(new BigDecimal("500")).size());
    }
}
