# PLANNING.md

> Estado: **completado**. H1–H9 implementadas, probadas desde `Main` y commiteadas una a una (Modo B).

## 1. Decisiones

| Tema | Decisión |
|---|---|
| Carpeta de referencia | `C:\Users\JesúsManuelPérezMart\Desktop\Ejercicios` (versiones: Hibernate 7.4.13.Final, MySQL Connector 26.10.0, Lombok 1.18.48, Jackson 3.2.4). |
| Modo de trabajo | **Modo B**: una historia cada vez; el usuario commitea. |
| Anexo A: `cliente_id NOT NULL` | Falta el tipo. Se usa `cliente_id INT NOT NULL`. |
| Anexo A: `telefono_contato` | Se respeta el nombre de la columna y se mapea con `@Column(name = "telefono_contato")` sobre el atributo `telefonoContacto`. |
| Anexo B: `clientes.json` | El ejemplo es un único objeto; se usa un **array** de clientes. |
| SessionFactory | Una sola clase: `org.example.SessionFactoryProvider` (Singleton), como en HelloHibernateG1. No se crea `HibernateUtil`. |
| Credenciales | `DB_USER` / `DB_PASSWORD` en `SessionFactoryProvider` y `DriverManagerProvider`; si faltan, `IllegalStateException`. |
| `init.sql` | Crea la BD y borra/crea las tablas: la BD queda vacía en cada ejecución. |
| `data.sql` | **No se usa**: los datos llegan de `clientes.json` (H1/H3). Insertarlos antes por SQL haría que H3 insertara 0 clientes. |
| Docker | Contenedor `taller-clientes` (`mysql:latest`, puerto **3307** → 3306) con usuario de aplicación `user` y BD `taller_clientes`; no se usa `root`. |
| Tipos | Wrappers (`Integer`) solo en atributos de entidades y en el genérico `Repository<T, ID>`; el resto usa `int` / `boolean`. |
| JDBC | Siempre `PreparedStatement` (también al ejecutar scripts). |
| `Main` | Un método `probarHx` por historia, llamados en orden. |

## 2. Estructura

```text
src/main/java/org/example
├── Main
├── SessionFactoryProvider
├── models
│   ├── Cliente
│   └── Cita
├── data
│   ├── DriverManagerProvider
│   └── FileManager
├── repository
│   ├── Repository<T, ID>
│   ├── ClienteRepository
│   └── CitaRepository
└── services
    ├── FicherosService
    ├── JdbcService
    └── HibernateService
src/main/resources
├── hibernate.cfg.xml
├── init.sql
└── clientes.json
```

## 3. Métodos

### Infraestructura
| Clase | Método | Retorno |
|---|---|---|
| SessionFactoryProvider | `obtenerSessionFactory()` | `SessionFactory` |
| SessionFactoryProvider | `cerrar()` | `void` |
| DriverManagerProvider | `obtenerConexion()` | `Connection` |
| FileManager | `leerTexto(Path ruta)` | `String` |
| FileManager | `escribirLineas(Path ruta, List<String> lineas)` | `void` |
| JdbcService | `ejecutarScript(Path script)` | `void` |
| Cliente | `agregarCita(Cita cita)` | `void` |

### Repositorios
| Clase | Método | Retorno |
|---|---|---|
| Repository<T, ID> | `guardar(T entidad)` | `T` |
| Repository<T, ID> | `buscarPorId(ID id)` | `Optional<T>` |
| ClienteRepository | `buscarConCitas(int id)` | `Optional<Cliente>` |
| CitaRepository | `buscarConImporteMayorQue(BigDecimal importe)` | `List<Cita>` |

### Historias
| Historia | Clase | Método | Retorno |
|---|---|---|---|
| H1 | FicherosService | `leerClientes(Path ruta)` | `List<Cliente>` |
| H2 | FicherosService | `generarAgenda(List<Cliente> clientes, LocalDate fecha, Path destino)` | `void` |
| H3 | JdbcService | `importarCliente(List<Cliente> clientes)` | `int` (insertados) |
| H4 | JdbcService | `registrarCita(int clienteId, Cita cita)` | `boolean` |
| H5 | JdbcService | `facturacionPorCliente()` | `List<String>` |
| H6 | HibernateService | `guardarClienteConCitas(Cliente cliente)` | `Cliente` |
| H7 | HibernateService | `buscarFichaCompleta(int clienteId)` | `Optional<Cliente>` |
| H8 | HibernateService | `moverCita(int citaId, int clienteDestinoId)` | `boolean` |
| H9 | HibernateService | `citasCaras(BigDecimal importeMinimo)` | `List<Cita>` |

## 4. Commits

Formato:

```
H1 leerClientes

 - Se hizo esto
 - Se hizo otra cosa
```

1. Documentación inicial y .gitignore
2. Estructura inicial del proyecto Maven y configuración
3. Entidades Cliente y Cita
4. H1 leerClientes
5. H2 generarAgenda
6. H3 importarCliente
7. H4 registrarCita
8. H5 facturacionPorCliente
9. Repository y ClienteRepository
10. H6 guardarClienteConCitas
11. H7 buscarFichaCompleta
12. H8 moverCita
13. H9 citasCaras
14. Fix ejecutarScript con PreparedStatement
15. Refactor tipos primitivos fuera de los atributos
16. Refactor Main con un método de prueba por historia
17. Documentación final: README y PLANNING
