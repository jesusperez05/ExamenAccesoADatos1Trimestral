# AGENTS.md

## Objetivo del proyecto

Un taller mecánico necesita una aplicación Java para gestionar sus clientes y las citas que concierta con ellos. Los datos de partida llegan en un fichero JSON: la aplicación los carga, genera la agenda de un día, los guarda en una base de datos MySQL y permite consultar y corregir las citas con Hibernate. Cada cliente puede ser un particular o una empresa, tiene unapersona de contacto y un historial de citas con su fecha, motivo e importe.

### Instrucciones generales

- Los métodos deben llamarse como indique la historia.
- Sólo se entregan el esquema de la base de datos (Anexo A) y el fichero de clientes.json (Anexo B). Todo lo demás debe hacerlo el alumno.
- `hibernate.cfg.xml` con credenciales por env vars `DB_USER` y `DB_PASSWORD`.
- Docker: comprobar antes; **no crear contenedor sin confirmación**. Si se crea, no usar `root`; crear usuario de app.
- `README.md` detallado.
- Si falta estructura: preguntar; si no se da, proponerla (en `PLANNING.md` si se pide).
- Si faltan métodos/firmas: preguntar y registrarlos en `AGENTS.md` (o `PLANNING.md`) antes de implementar.

### Flujo de trabajo y commits

- Confirmar modo antes de empezar:
  - **Modo A**: agente implementa todo por partes.
  - **Modo B**: usuario pide una historia; agente implementa solo esa, la prueba y da el commit exacto; usuario commitea y avisa.
- Commits en el momento correcto, nunca al final. Puede haber commits extra (config/fix/docs).
- `PLANNING.md`: orden, métodos/firmas y commit previsto por historia/fase.
- No mezclar historias en un commit.

### Tokens

- Responder solo lo justo y necesario. No hablar de más.
- Sin repetir código ni resumir lo ya hecho.
- Leer solo archivos necesarios. Sin alternativas largas no pedidas.

### Especificación del ejercicio (rellenar por práctica)

- **Dominio**: (descripción breve)
- **Entidades/campos**:
- **BD/SQL**:
- **Métodos requeridos** (si no se dan, proponer en `PLANNING.md` con firma y propósito):

| Método | Parámetros | Retorno | Propósito |
|---|---|---|---|
|  |  |  |  |

### Historias de Usuario

Se irán implementando poco a poco, pregunta al usuario y poco a poco te dirá y él hará commits

### Anexo A. Estructura de la base de datos

```
CREATE DATABASE IF NOT EXISTS taller_clientes;
USE taller_clientes;

CREATE TABLE cliente(
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(80) NOT NULL,
  tipo VARCHAR(30) NOT NULL,
  fecha_alta DATE,
  persona_contacto VARCHAR(80) NOT NULL,
  telefono_contato VARCHAR(20),
  ultima_cita DATE
);

CREATE TABLE cita(
  id INT AUTO_INCREMENT PRIMARY KEY,
  fecha DATE NOT NULL,
  motivo VARCHAR(100),
  importe DECIMAL(8,2) NOT NULL,
  cliente_id NOT NULL,
  FOREIGN KEY (cliente_id) REFERENCES cliente(id)
);
```
(La relación entre cliente y cita debe mapearse en Hibernate como bidireccional (1 a N)).

### Anexo B. Fichero de datos

```
{
  "nombre": "Transportes Lara",
  "tipo": "Empresa",
  "fechaAlta": "2020-09-01",
  "personaContacto": "Elena Lara",
  "telefonoContacto": "600777888",
  "citas": [
      { "fecha": "2025-03-25", "motivo": "Revisión de frenos", "importe": 120.00 }
  ]
}
```

### Anexo C. Ejemplo de fichero de agenda (H2)

```
Ejemplo orientativo

AGENDA DEL 2025-03-05
=====================
Hermanos Pardo - Cambio de aceite
Transportes Lara - Revisión de frenos

Total de citas: 2
```
---

# Tecnología

- Java 27
- Lombok
- MySQL
- Hibernate
- Jackson
- ObjectMapper
- JavaTimeModule
- JDBC
- Caen más cosas pero principalmente eso, fíjate en la carpeta mencionada más adelante.
---

# Principios generales

## Legibilidad antes que complejidad

Se priorizarán soluciones simples y fáciles de entender.

No introducir patrones de diseño avanzados si no aportan un beneficio claro al ejercicio.

Todo desarrollador de nivel principiante/intermedio debe ser capaz de comprender el código sin dificultad.

## Programación orientada a objetos

Toda la lógica debe modelarse mediante objetos.

Evitar clases utilitarias gigantes con métodos estáticos para todo.

Cada clase debe representar una responsabilidad concreta.

## Uso de tipos objeto

Utilizar wrappers en lugar de tipos primitivos cuando representen atributos del dominio. *Importante, sólo para atributos*

### Correcto

```java
private Integer id;
private Integer nivel;
private Integer ps;
```

### Evitar

```java
private int id;
private int nivel;
private int ps;
```

## Nombres en español

Todos los identificadores deben escribirse en español.

## Métodos pequeños y descriptivos

Cada método debe realizar una única tarea.

## Evitar flujos abruptos

No utilizar `break`, `continue` ni `return;` para controlar el flujo de ejecución.

Utilizar variables booleanas descriptivas cuando sea necesario.

Se permite `return valor;` cuando el método deba devolver un resultado.

---

# Documentación

## Comentarios

No utilizar comentarios tradicionales (`//` o `/* */`).

## JavaDoc

Toda clase píºblica y método píºblico deberá incluir JavaDoc descriptivo.

```java
/**
 * Lee el fichero JSON y convierte su contenido en una colección.
 *
 * @return colección obtenida desde el archivo.
 */
```

---

# Lombok

Utilizar Lombok para reducir código repetitivo.

Preferiblemente:

```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
```

---

# Principios SOLID

## S - Single Responsibility Principle

Cada clase debe tener una íºnica responsabilidad.

## O - Open Closed Principle

Las funcionalidades deben poder ampliarse sin modificar innecesariamente el código existente.

## L - Liskov Substitution Principle

Preferir composición frente a herencia cuando no exista una necesidad clara.

## I - Interface Segregation Principle

Crear interfaces específicas y con responsabilidades reducidas.

## D - Dependency Inversion Principle

Depender de abstracciones cuando aporte claridad al diseño.

---

# Estructura recomendada

```text
src
└── main
    └── java
        └── org.example
            ├── services
            │   ├── FicherosService
            │   ├── JdbcService
            │   └── HibernateService
            ├── repository
            │   ├── ClienteRepository
            │   ├── Repository (Interfaz)
            │   └── CitaRepository
            ├── data
            │   ├── DriverManager
            │   ├── HibernateUtil
            │   └── FileManager
            ├── models
            │   ├── Cliente
            │   └── Cita            
            ├── SessionFactoryManager
            ├── pom.xml
            ├── hibernate.cfg.xml
            └── resources
                ├── data.sql
                ├── init.sql
                └── clientes.json                    
```

---

# Requisitos específicos de la práctica

---

# Responsabilidades Arquitectónicas (Servicio vs. Repositorio)

- La capa de servicio (`HibernateService`) es la íºnica responsable de orquestar los casos de uso y delimitar el inicio, confirmación o cancelación de las transacciones (`beginTransaction()`, `commit()`, `rollback()`).
- La capa de servicio no debe escribir ni ejecutar directamente consultas HQL, Criteria o SQL.
- La capa de repositorio (`Repository` / `DAO`) abstrae el acceso a datos actuando como una colección del dominio para gestionar los *aggregate roots*.
- Los repositorios no delimitan transacciones y tienen prohibido invocar métodos de control transaccional como `beginTransaction()`, `commit()` o `rollback()`.
- Los repositorios deben reutilizar siempre la sesión activa vinculada al hilo actual mediante `getCurrentSession()`, ejecutando sus operaciones dentro de la transacción gestionada por el servicio.
- Los repositorios no deben contener reglas ni validaciones de negocio complejas.
- La dirección de las dependencias entre capas es estrictamente unidireccional: `Servicio` â†’ `Repositorio` â†’ `Hibernate` / `Base de datos`.
- La inyección de dependencias entre las distintas capas debe realizarse a través del constructor, declarando los atributos como `private final`.


# Permitido

- Uso del stack tecnológico compuesto por Java 27, Maven, Lombok, MySQL e Hibernate.
- Creación de un proyecto Maven estructurado en capas con los paquetes `models`, `repository`, `services` (`HibernateService`) y la clase `Main`.
- Configuración de la conexión en `hibernate.cfg.xml` mediante lectura obligatoria de las variables de entorno `DB_USER` y `DB_PASSWORD`.
- Lanzamiento explícito de una excepción o error en la inicialización de la `SessionFactory` si faltan las variables de entorno requeridas.
- Preparación e inicialización de la base de datos a partir de los archivos de script `init.sql` y `data.sql` desde la clase `Main`.
- Inyección de dependencias por constructor declarando los atributos como `private final`.
- Administración de la `SessionFactory` como un Singleton a través de `SessionFactoryProvider`.
- Declaración de entidades persistentes con anotaciones de Jakarta Persistence como `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@Column`, `@ManyToOne` y `@OneToMany`.
- Inicialización explícita de colecciones en las entidades contenedoras dentro de su declaración utilizando colecciones vacías como `new ArrayList<>()`.
- Mantenimiento coherente de relaciones mediante métodos helper de sincronización bidireccional en las entidades.
- Exclusión de colecciones o relaciones en `toString()` para prevenir recursión infinita (por ejemplo con `@ToString.Exclude` de Lombok o sobrescritura manual).
- Retorno y manejo obligatorio de `Optional<T>` en consultas unitarias para evitar estrictamente la presencia de valores `null`.
- No crear DTOs/records para consultas salvo que se pidan explícitamente; en Hibernate devolver entidades/Optional/listas según el caso.
- Consultas HQL/JPQL mediante `SelectionQuery` o `createSelectionQuery()` parametrizando nombres de variables para prevenir inyección SQL. Para listas usar `getResultList()` y para un único resultado `uniqueResultOptional()` (opciones preferidas).
- Delimitación y gestión de transacciones (`beginTransaction()`, `commit()`, `rollback()`) ubicadas exclusivamente en la capa de Servicio.
- Cierre automático e implícito de recursos, flujos y sesiones de persistencia mediante bloques `try-with-resources`.
- Modelado orientado a objetos con código sencillo, directo y comprensible para un nivel de 2Âº DAM.
- Reducción de código repetitivo usando Lombok al máximo posible (`@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@Builder`, `@RequiredArgsConstructor`, etc.) cuando encaje.
- Fase de análisis y propuesta de un plan en modo de solo lectura antes de efectuar cualquier modificación de código.
- Registro del historial de cambios mediante **commits atómicos** etiquetados por cada historia de usuario (El usuario debe decidir cómo organizarlo, ya sea te dice que te encargas tíº o haces una cosa, el usuario comitea y sigues, y así...)

# Restricciones

- Es imprescindible trabajar en todo momento *sólo con lo que hay en "C:\Users\Usuario\Desktop\Ejercicios"* NO inventes.
- *Obligatoriamente no tener ningíºn null*, siempre lo máximo que se pueda Optional o evitarlos.
- *No trabajamos con hilos* así que nada de synchronized, etc.
- No hagas sobreingeniería y evita orphanRemoval
- No usar .flush()
- **Uso de nulos**: Queda estrictamente prohibido devolver o manejar valores `null`. Se deben emplear objetos `Optional` en consultas de un solo registro y listas vacías para consultas míºltiples (evitando `Optional<List<T>>`).
- **Llamadas a `Optional.get()`**: Prohibido invocar directamente el método `.get()` sin comprobar con `.isPresent()` previamente, así como declarar `Optional` en campos de entidades o parámetros de métodos.
- **Sincronización manual (`session.flush()`)**: Prohibido llamar manualmente a `session.flush()` de forma rutinaria, ya que destruye la optimización por lotes (*batching*) y genera ejecuciones SQL innecesarias.
- **Carga inmediata (`FetchType.EAGER`)**: Prohibido mantener la estrategia `FetchType.EAGER` en relaciones `@ManyToOne` o `@OneToOne`; es obligatorio cambiarla a `FetchType.LAZY` para evitar problemas de rendimiento.
- **Sobreingeniería y cascadas peligrosas**: Prohibido el uso de `orphanRemoval` para prevenir eliminaciones accidentales. Queda prohibido aplicar `CascadeType.REMOVE` o `CascadeType.ALL` en relaciones de muchos a muchos (`@ManyToMany`).
- **Recursión en `toString()`**: Prohibido incluir colecciones o relaciones entre entidades dentro del método `toString()`, evitando excepciones de desbordamiento de memoria (`StackOverflowError`).
- **Borrado de entidades no gestionadas**: Prohibido pasar entidades en estado *transient* o *detached* directamente a `session.remove()` sin haberlas obtenido con `find()` o sincronizado con `merge()` previamente.
- **Concatenación de SQL/HQL e inyección**: Prohibido construir sentencias SQL o HQL concatenando cadenas de texto (incluido partir la query con `+`). Usar una única cadena literal/text block y parámetros nombrados (`setParameter`). Prohibido `Statement` con datos variables.
- **Cierre manual de sesiones contextuales**: Prohibido invocar `session.close()` manualmente cuando la sesión se obtenga mediante `getCurrentSession()`, ya que la transacción se encarga de su cierre al confirmar o cancelar.
- **Transacciones en capas incorrectas**: Prohibido iniciar, confirmar o revertir transacciones (`beginTransaction()`, `commit()`, `rollback()`) o gestionar sesiones (`openSession()`, `close()`) dentro de Repositorios o DAOs, siendo una responsabilidad exclusiva de la capa de Servicio.
- **Instrucciones de flujo abrupto**: Prohibido utilizar `break`, `continue` o sentencias `return;` sin valor para manipular el flujo de ejecución.
- **Multihilo y sincronización**: Prohibida la programación multihilo, el uso de hilos manuales o el modificador `synchronized`.
- **Tipos primitivos en atributos**: Prohibido utilizar tipos primitivos (`int`, `double`) para definir los atributos del dominio; es obligatorio emplear sus clases envolventes (`Integer`, `Double`).
- **Comentarios en línea tradicionales**: Prohibido el uso de comentarios tradicionales (`//` o `/* */`); la documentación de elementos píºblicos debe hacerse exclusivamente con JavaDoc.
- **Exposición y captura genérica de excepciones**: Prohibido propagar `SQLException` fuera de la capa de datos o capturar `Exception` genérica tragándose los errores sin registrarlos.
- **Credenciales en código fuente**: Prohibido hardcodear credenciales en el código fuente o subirlas al repositorio Git; deben leerse mediante variables de entorno (`DB_USER`, `DB_PASSWORD`). En `SessionFactory`, está prohibido utilizar valores por defecto con `.orElse("")` si faltan las variables de entorno.
- **Inclusión de código comentado y temporales en Git**: Prohibido realizar commits con código comentado o incluir archivos de compilación, entorno o configuración de IDE (`target/`, `.env`, `.idea/`) en el repositorio.

# Especificaciones del código

- No se permite crear datos manualmente dentro del código.
- Utilizar variables booleanas descriptivas cuando sea necesario.
- Se permite `return valor;` cuando el método deba devolver un resultado.
- Lee las instrucciones de las clases
- Usa el esqueleto de las clases ya existentes. Antes de añadir o modificar algíºn método, pregíºntame.
- Usa un código sencillo de entender para los alumnos. No optimices.
- Usa Optional en vez de null.
- La relación entre Cliente y Cita debe mapearse en Hibernate como bidireccional (1 a N).
- La clase principal Main, desde la que se prueba cada historia en orden, partiendo de la base de datos vacía. Se usará data.sql y init.sql para cargar las cosas. í‰stos tendrán los datos separados, es decir, init.sql por ejemplo los insert, etc y el resto data.sql.
- La ruta que te di antes de donde sacar la información es para que te orientes, no para que incluyas todo. Es decir, que si es una app con Hibernate no te comas la cabeza con otras cosas que no son necesarias.
- En el SessionFactory si no están las variables de entorno que no use .orElse("") que salga un error/excepción de que no están.

---

# Lista de comprobación

Antes de finalizar una implementación comprobar:

- [ ] Cada clase tiene una íºnica responsabilidad.
- [ ] Los métodos están nombrados en español.
- [ ] Existe JavaDoc en elementos píºblicos.
- [ ] No se utilizan `break`, `continue` ni `return;` innecesarios.
- [ ] Se utilizan objetos del dominio en lugar de primitivos cuando procede.
- [ ] Se respetan los principios SOLID.
- [ ] El código es comprensible para un estudiante de 2º DAM.
- [ ] Debe hacerse commits atómicos para cada cosa que se vaya haciendo.
- [ ] A la hora de planearlo quiero que me digas cómo pondrás los métodos.



