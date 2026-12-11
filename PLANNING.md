# PLANNING.md

> Estado: **propuesta pendiente de confirmación**. Las historias (H1…Hn) y sus métodos son provisionales hasta que el usuario dé su enunciado; se ajustarán nombres y firmas a lo que indique cada historia.

## 1. Decisiones y observaciones previas

| Tema | Decisión propuesta |
|---|---|
| Carpeta de referencia | `C:\Users\JesúsManuelPérezMart\Desktop\Ejercicios` (versiones: Hibernate 7.4.13.Final, MySQL Connector 26.10.0, Lombok 1.18.48, Jackson 3.2.4). |
| Modo de trabajo | **Modo B**: una historia cada vez; el usuario commitea. |
| Anexo A: `cliente_id NOT NULL` | Falta el tipo. Se usará `cliente_id INT NOT NULL`. |
| Anexo A: `telefono_contato` | Se respeta el nombre de la columna y se mapea con `@Column(name = "telefono_contato")` sobre el atributo `telefonoContacto`. |
| Anexo B: `clientes.json` | El ejemplo es un único objeto; se asume un **array** de clientes. |
| `SessionFactoryManager` / `SessionFactoryProvider` / `HibernateUtil` | Se unifica en una sola clase: `org.example.SessionFactoryProvider` (Singleton), como en HelloHibernateG1. |
| `hibernate.cfg.xml` | En `src/main/resources`. Usuario y contraseña se inyectan desde `DB_USER` / `DB_PASSWORD`; si faltan, `IllegalStateException`. |
| Scripts SQL | `init.sql`: crea la BD y borra/crea las tablas (BD vacía en cada ejecución). `data.sql`: solo se creará si alguna historia necesita INSERT, ya que los datos llegan de `clientes.json`. Se ejecutan desde `Main` con JDBC. |
| Docker | Contenedor `taller-clientes` (`mysql:latest`, puerto **3307** → 3306) con usuario de aplicación `user` y BD `taller_clientes`; no se usa `root`. |
| Maven | `mvn` no está en el PATH; se compilará desde IntelliJ (o se añadirá Maven Wrapper si el usuario lo pide). |

## 2. Estructura propuesta

```text
src/main/java/org/example
├── Main
├── SessionFactoryProvider       (Singleton de SessionFactory)
├── models
│   ├── Cliente          (@Entity, @OneToMany(mappedBy = "cliente") List<Cita> citas)
│   └── Cita             (@Entity, @ManyToOne(fetch = LAZY) Cliente cliente)
├── data
│   ├── DriverManagerProvider    (conexiones JDBC para ejecutar scripts)
│   └── FileManager              (lectura/escritura de ficheros de texto)
├── repository
│   ├── Repository<T, ID>        (interfaz)
│   ├── ClienteRepository
│   └── CitaRepository
└── services
    ├── FicherosService          (JSON ↔ objetos, agenda .txt)
    ├── JdbcService              (ejecución de init.sql / data.sql)
    └── HibernateService         (casos de uso y transacciones)
src/main/resources
├── hibernate.cfg.xml
├── init.sql
├── data.sql
└── clientes.json
```

## 3. Dependencias (pom.xml)

Hibernate ORM 7.4.13.Final, MySQL Connector/J 26.10.0, Jackson Databind 3.2.4 (`tools.jackson`, ya trae soporte de `java.time`), Lombok 1.18.48.

## 4. Métodos y firmas propuestos

### data
| Clase | Método | Retorno | Propósito |
|---|---|---|---|
| SessionFactoryProvider | `obtenerSessionFactory()` | `SessionFactory` | Devuelve la única instancia; lanza excepción si faltan env vars. |
| SessionFactoryProvider | `cerrar()` | `void` | Cierra la SessionFactory al terminar. |
| DriverManagerProvider | `obtenerConexion()` | `Connection` | Conexión JDBC con `DB_USER` / `DB_PASSWORD`. |
| FileManager | `leerTexto(Path ruta)` | `String` | Lee un fichero completo. |
| FileManager | `escribirLineas(Path ruta, List<String> lineas)` | `void` | Escribe las líneas en un fichero de texto. |

### repository
| Clase | Método | Retorno | Propósito |
|---|---|---|---|
| Repository<T, ID> | `guardar(T entidad)` ✅ | `T` | `persist` en la sesión actual (implementado en ClienteRepository). |
| Repository<T, ID> | `buscarPorId(ID id)` ✅ | `Optional<T>` | `find` en la sesión actual (ClienteRepository y CitaRepository). |
| Repository<T, ID> | `buscarTodos()` | `List<T>` | Consulta HQL de todos. |
| CitaRepository | `buscarPorFecha(LocalDate fecha)` | `List<Cita>` | Citas de un día (HQL parametrizada). |
| ClienteRepository | `buscarPorNombre(String nombre)` | `Optional<Cliente>` | Cliente por nombre. |

### models (helpers)
| Clase | Método | Propósito |
|---|---|---|
| Cliente | `agregarCita(Cita cita)` | Añade la cita y asigna `cita.setCliente(this)`. |

### services (provisional, se ajustará a las historias)
| Historia | Clase | Método | Retorno |
|---|---|---|---|
| H1 leerClientes ✅ | FicherosService | `leerClientes(Path ruta)` | `List<Cliente>` |
| H2 generarAgenda ✅ | FicherosService | `generarAgenda(List<Cliente> clientes, LocalDate fecha, Path destino)` | `void` |
| H3 importarCliente ✅ | JdbcService | `importarCliente(List<Cliente> clientes)` | `Integer` (insertados) |
| H4 registrarCita ✅ | JdbcService | `registrarCita(Integer clienteId, Cita cita)` | `Boolean` (false si el cliente no existe) |
| H5 facturacionPorCliente ✅ | JdbcService | `facturacionPorCliente()` | `List<String>` (una línea por cliente) |
| H6 guardarClienteConCitas ✅ | HibernateService | `guardarClienteConCitas(Cliente cliente)` | `Cliente` |
| H7 buscarFichaCompleta ✅ | HibernateService | `buscarFichaCompleta(Integer clienteId)` | `Optional<Cliente>` (con citas, vía `ClienteRepository.buscarConCitas`) |
| H8 moverCita ✅ | HibernateService | `moverCita(Integer citaId, Integer clienteDestinoId)` | `Boolean` (false si no existe la cita o el destino) |
| H9 citasCaras ✅ | HibernateService | `citasCaras(BigDecimal importeMinimo)` | `List<Cita>` (vía `CitaRepository.buscarConImporteMayorQue`) |
| (provisional) Consultar citas | HibernateService | `consultarCitasDeCliente(String nombre)` | `List<Cita>` |
| (provisional) Corregir cita | HibernateService | `corregirImporteCita(Integer idCita, BigDecimal importe)` | `Optional<Cita>` |

Infraestructura de BD: `JdbcService.ejecutarScript(Path script)` → `void`.

## 5. Orden y commits previstos

Formato de commit:

```
H1 leerClientes
 - Se hizo esto
 - Se hizo otra cosa
```

| Fase | Contenido | Título del commit |
|---|---|---|
| 0 | `.gitignore` (añadir `.idea/`, `.env`), `AGENTS.md`, `PLANNING.md` | `Documentación inicial y .gitignore` |
| 1 | `pom.xml`, `hibernate.cfg.xml`, `SessionFactoryProvider`, `DriverManagerProvider`, `FileManager`, `init.sql`, `clientes.json`, `JdbcService`, `Main` | `Estructura inicial del proyecto Maven y configuración` |
| 2 | Entidades `Cliente`, `Cita` (1:N bidireccional) | `Entidades Cliente y Cita` |
| 3 | `Repository`, `ClienteRepository`, `CitaRepository` | `Repositorios de Cliente y Cita` |
| H1…Hn | Una historia por commit, probada desde `Main` | `Hx <nombreMetodo>` |
| Final | `README.md` detallado | `README del proyecto` |
