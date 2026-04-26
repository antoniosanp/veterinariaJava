# Clínica Veterinaria "Huellas Sanas"

Sistema de gestión interna para clínica veterinaria desarrollado en **Java 21** con **Maven**, siguiendo el patrón arquitectónico **MVC** y **DAO** con conexión nativa JDBC a PostgreSQL.

## Problemas operativos resueltos

1. **Pérdida del historial médico**: Se centraliza el historial en la tabla `diagnostico`, vinculada unívocamente a cada `cita`. Esto permite consultar todos los diagnósticos por mascota de forma rápida y unificada.
2. **Conflictos de agenda**: El sistema valida automáticamente que un veterinario y una mascota no tengan citas superpuestas mediante restricciones UNIQUE en BD y validaciones explícitas en `CitaService`.
3. **Información desconectada y pérdida de datos**: Todas las entidades (clientes, mascotas, veterinarios, citas, diagnósticos) viven en un único modelo relacional con claves foráneas, garantizando integridad referencial.

## Arquitectura MVC

```
View (ConsoleView / SwingView)
   ↑↓
Controller (MainController, AuthController, ...)
   ↑↓
Service (AuthService, CitaService, RegistroIntegralService)
   ↑↓
DAO (UsuarioDAOImpl, CitaDAOImpl, ...)
   ↑↓
DB (PostgreSQL vía JDBC)
```

- **Vista** nunca accede directamente a la base de datos.
- **Modelos** (entidades) no contienen lógica de interfaz.
- **Controladores** son agnósticos a la vista: reciben la interfaz `View` por inyección de dependencias.

## Patrón DAO

Cada entidad tiene:
- Interfaz DAO que extiende `GenericDAO<T, ID>`.
- Implementación `*DAOImpl` que reutiliza `GenericDAOImpl` definiendo solo SQL, mapeo y parámetros.
- Todas las conexiones, `PreparedStatement` y `ResultSet` se liberan con **try-with-resources**.

## Seguridad y autenticación

- Módulo de login básico en `AuthService`.
- Contraseñas encriptadas con **SHA-256** (`util.PasswordUtil`). Nunca se almacenan ni leen en texto plano.

## Transaccionalidad (Registro Integral)

El flujo crítico de "nueva mascota + primera cita" está blindado en `RegistroIntegralService`:
- `conn.setAutoCommit(false)`
- Inserta mascota → verifica conflictos → inserta cita
- `conn.commit()` si todo OK; `conn.rollback()` si falla.
- Garantiza que no queden datos huérfanos.

## Pruebas unitarias

Ubicadas en `src/test/java/service/`:
- `AuthServiceTest`: valida registro, login exitoso, login fallido y email duplicado.
- `CitaServiceTest`: valida que el sistema rechace citas superpuestas para mismo veterinario o misma mascota, y que rechace fechas pasadas.

Las pruebas usan **mocks manuales** (DAO en memoria) para aislar la lógica de negocio sin depender de la base de datos real.

## Requisitos

- Java 21+
- Maven 3.9+ (o compilar manualmente con `javac`)
- PostgreSQL 14+ con el script `database.sql` ejecutado.

## Configuración de BD

Edita `src/main/resources/database.properties`:

```properties
db.url=jdbc:postgresql://host:puerto/basedatos?sslmode=require
db.user=usuario
db.password=contraseña
db.driver=org.postgresql.Driver
```

## Compilación y ejecución

```bash
# Compilar
mvn compile

# Ejecutar (vista de consola por defecto)
mvn exec:java -Dexec.mainClass="Main"

# Ejecutar con vista Swing
# Cambia en src/main/resources/app.properties: view.type=swing

# Ejecutar tests
mvn test
```

## Esquema de base de datos

Ver `database.sql`. Tablas principales:
- `users` — usuarios del sistema (autenticación).
- `cliente` — dueños de mascotas.
- `veterinario` — médicos veterinarios.
- `mascota` — pacientes (fk a cliente).
- `cita` — agendas médicas (fk a veterinario y mascota; UNIQUE fecha+vet, UNIQUE fecha+mascota).
- `diagnostico` — historial médico (fk única a cita).

## POO y buenas prácticas

- **Herencia / Polimorfismo**: `Persona` es abstracta; `Usuario`, `Cliente` y `Veterinario` la extienden.
- **Encapsulamiento**: todas las entidades ocultan estado interno y exponen getters/setters.
- **Abstracción**: `GenericDAO<T, ID>` y `View` definen contratos claros.
- **Inyección de dependencias**: controladores y servicios reciben sus colaboradores por constructor.

