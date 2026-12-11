# Taller de clientes

Aplicación Java de consola para un taller mecánico que gestiona sus clientes (particulares o empresas) y las citas que concierta con ellos.

Los datos de partida llegan en `clientes.json`. La aplicación:

1. Los carga en memoria con **Jackson**.
2. Genera la agenda de un día en un fichero de texto.
3. Los guarda en **MySQL** con **JDBC**.
4. Permite consultarlos y corregirlos con **Hibernate**.

## Tecnologías

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 27 | Lenguaje |
| Maven | — | Dependencias y compilación |
| Hibernate ORM | 7.4.13.Final | Persistencia de entidades (H6–H9) |
| MySQL Connector/J | 26.10.0 | Driver JDBC |
| Jackson Databind | 3.2.4 | Lectura de JSON (H1); ya trae soporte para `LocalDate` |
| Lombok | 1.18.48 | Getters, setters, constructores y builder |
| Docker | — | Servidor MySQL |

## Requisitos

- JDK 27.
- Docker Desktop.
- IntelliJ IDEA (o Maven instalado).

## Puesta en marcha

### 1. Base de datos en Docker

Se usa un contenedor propio con un usuario de aplicación (no se usa `root`):

```bash
docker run -d --name taller-clientes -p 3307:3306 \
  -e MYSQL_ROOT_PASSWORD=<contraseña_root> \
  -e MYSQL_DATABASE=taller_clientes \
  -e MYSQL_USER=user \
  -e MYSQL_PASSWORD=pwd \
  mysql:latest
```

El contenedor ya existe en este equipo. Para arrancarlo de nuevo:

```bash
docker start taller-clientes
```

MySQL queda accesible en `localhost:3307`.

### 2. Variables de entorno

Las credenciales **no** están en el código ni en `hibernate.cfg.xml`. Se leen de:

| Variable | Valor |
|---|---|
| `DB_USER` | `user` |
| `DB_PASSWORD` | `pwd` |

En IntelliJ: **Run → Edit Configurations → Main → Environment variables** → `DB_USER=user;DB_PASSWORD=pwd`.

Si falta alguna, la aplicación se detiene con `IllegalStateException: Falta la variable de entorno ...`.

### 3. Ejecutar

Ejecutar `org.example.Main` desde IntelliJ, con el directorio de trabajo en la raíz del proyecto.

`Main` hace lo siguiente:

1. Ejecuta `init.sql`, que borra y vuelve a crear las tablas, así que siempre parte de la base de datos vacía.
2. Prueba las historias H1 a H9 en orden, cada una en su método `probarHx`.

## Estructura

```text
src/main/java/org/example
├── Main                        Prueba las historias en orden
├── SessionFactoryProvider      Singleton de la SessionFactory de Hibernate
├── models
│   ├── Cliente                 Entidad cliente (1) con su lista de citas
│   └── Cita                    Entidad cita (N) con su cliente
├── data
│   ├── DriverManagerProvider   Conexiones JDBC
│   └── FileManager             Lectura y escritura de ficheros con Files
├── repository
│   ├── Repository<T, ID>       Interfaz común: guardar y buscarPorId
│   ├── ClienteRepository       Consultas de clientes con Hibernate
│   └── CitaRepository          Consultas de citas con Hibernate
└── services
    ├── FicherosService         JSON y agenda (H1, H2)
    ├── JdbcService             Scripts SQL y operaciones JDBC (H3, H4, H5)
    └── HibernateService        Casos de uso con Hibernate y transacciones (H6–H9)
src/main/resources
├── hibernate.cfg.xml           Configuración de Hibernate (sin credenciales)
├── init.sql                    Esquema de la base de datos (Anexo A)
└── clientes.json               Datos de partida (Anexo B)
```

### Capas

- **Servicios**: orquestan cada caso de uso.
  - `HibernateService` es el único que abre, confirma (`commit`) o deshace (`rollback`) las transacciones de Hibernate.
  - `JdbcService` hace lo mismo con `setAutoCommit(false)`.
- **Repositorios**: acceden a los datos con `getCurrentSession()`.
  - No gestionan transacciones.
  - Las consultas son HQL con parámetros nombrados (`createSelectionQuery` + `setParameter`).
- **Dependencias**: se inyectan por constructor (`private final` + `@RequiredArgsConstructor`).

## Modelo

`Cliente` 1 ── N `Cita`, con relación **bidireccional**:

- **`Cliente.citas`**: `@OneToMany(mappedBy = "cliente", cascade = PERSIST)`, que guarda las citas junto al cliente. Se inicializa con `new ArrayList<>()`.
- **`Cita.cliente`**: `@ManyToOne(fetch = LAZY)` sobre `cliente_id`.
- **`agregarCita(Cita)`**: mantiene sincronizados los dos lados de la relación.
- **Relaciones fuera de `toString` y `equals`**: se excluyen para evitar recursión infinita.
- **Lectura del JSON**: `FicherosService` enlaza cada cita con su cliente después de leer el JSON (método privado `enlazarCitas`).

## Historias de usuario

| Historia | Servicio | Método | Qué hace |
|---|---|---|---|
| H1 | Ficheros | `leerClientes(Path)` | Carga `clientes.json` en una lista de clientes con sus citas. |
| H2 | Ficheros | `generarAgenda(List<Cliente>, LocalDate, Path)` | Escribe la agenda del día indicado. Las citas van ordenadas por nombre de cliente, con el formato del Anexo C. Si no hay citas, lo indica. |
| H3 | JDBC | `importarCliente(List<Cliente>)` | Inserta solo los clientes que no existían (mismo nombre y persona de contacto) junto con sus citas, en una transacción. Devuelve cuántos insertó. Si se ejecuta dos veces seguidas, la segunda inserta 0. |
| H4 | JDBC | `registrarCita(int, Cita)` | Inserta la cita y actualiza `ultima_cita` del cliente en una misma transacción. Devuelve `false` si el cliente no existe. |
| H5 | JDBC | `facturacionPorCliente()` | Devuelve el importe total facturado por cada cliente (`SUM` + `GROUP BY`). |
| H6 | Hibernate | `guardarClienteConCitas(Cliente)` | Guarda un cliente nuevo con sus citas en una sola operación (cascada `PERSIST`). |
| H7 | Hibernate | `buscarFichaCompleta(int)` | Devuelve `Optional<Cliente>` con todas sus citas (`LEFT JOIN FETCH`). |
| H8 | Hibernate | `moverCita(int, int)` | Pasa una cita a otro cliente conservando fecha, motivo e importe. Devuelve `false` si no existe la cita o el cliente destino. |
| H9 | Hibernate | `citasCaras(BigDecimal)` | Lista las citas con importe mayor que el indicado, de mayor a menor, con el nombre del cliente y de su persona de contacto. |

## Salida esperada (resumen)

```
--- H2 generarAgenda ---
AGENDA DEL 2025-03-25
=====================
Transportes Lara - Revisión de frenos

Total de citas: 1

--- H3 importarCliente ---
Primera importación. Clientes insertados: 1
Segunda importación. Clientes insertados: 0

--- H5 facturacionPorCliente ---
Cliente 1: 180.00 €

--- H9 citasCaras ---
2025-03-25 - Revisión de frenos - 120.00 € - Transportes Lara (Elena Lara)
2025-04-10 - Cambio de aceite - 60.00 € - Hermanos Pardo (Luis Pardo)
```

## Decisiones

- **`init.sql`**: corrige `cliente_id` del Anexo A, al que le faltaba el tipo, con `INT NOT NULL`. Además empieza con `DROP TABLE` para partir siempre de la base de datos vacía.
- **`telefono_contato`**: se respeta el nombre de la columna del Anexo A y se mapea sobre el atributo `telefonoContacto`.
- **`clientes.json`**: es un array de clientes. El ejemplo del Anexo B, que es un solo objeto, va como único elemento.
- **`data.sql`**: no se usa, porque los datos llegan del JSON. Si se insertaran antes por SQL, H3 insertaría 0 clientes.
- **`ultima_cita`**:
  - Solo la actualiza H4, con la fecha de la cita registrada.
  - H8 no la recalcula.
- **Datos de prueba de H4 y H6**: se crean en `Main` con `builder()`, porque esas historias necesitan objetos nuevos que no están en el JSON.
- **Ficheros de agenda**: los `agenda_*.txt` generados se guardan en la raíz del proyecto y están en `.gitignore`.
