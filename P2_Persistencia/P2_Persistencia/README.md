# Fuchebol Champagne — Gestión de jugadores

Proyecto de la Fase 2 de DAW: aplicación web con Spring Boot y persistencia en MySQL.
Es un módulo de mi proyecto intermodular **Fuchebol Champagne**.

## Tecnologías
- Java 21 · Spring Boot 4
- Spring MVC + Thymeleaf
- Spring Data JPA + Hibernate
- MySQL
- Lombok y Jakarta Validation

## Modelo de datos
- **Equipo** (entidad padre) 1:N **Jugador** (entidad principal)
- **Equipo** N:M **Competicion** (tabla intermedia `equipo_competicion`)
- Enums guardados como texto: `EstadoJugador` (DISPONIBLE, LESIONADO, SANCIONADO) y `Posicion`

## Estructura del proyecto
- `modelos`: entidades JPA y enums
- `repositorio`: repositorios de Spring Data JPA
- `dto`: DTOs de listado y de formulario
- `servicio`: lógica de negocio y transacciones
- `controlador`: controladores MVC
- `excepciones`: excepción propia y manejo global de errores (404 y 409)
- `config`: carga inicial de datos (CommandLineRunner)

## Cómo arrancarlo
1. Encender MySQL (XAMPP o el servicio de Windows).
2. En IntelliJ: **Run → Edit Configurations → Environment variables**:
   ```
   DB_URL=jdbc:mysql://localhost:3306/fuchebol?createDatabaseIfNotExist=true
   DB_USERNAME=root
   DB_PASSWORD=tu_contraseña
   ```
3. Ejecutar `P2PersistenciaApplication`.
4. Abrir http://localhost:8080

La base de datos y las tablas se crean solas. La primera vez se cargan 25 jugadores,
5 equipos y 3 competiciones. Al reiniciar no se duplican.

## Funcionalidades
- Listado de jugadores paginado, ordenable y con filtros (nombre, equipo y estado)
- Alta, edición y borrado de jugadores con validación
- Cambio rápido de estado desde el listado
- Gestión de equipos con el número de jugadores de cada uno
- Página 404 si algo no existe y página 409 si no se puede borrar

## Rutas principales
| Ruta | Método | Qué hace |
|---|---|---|
| `/jugadores` | GET | Listado con filtros y paginación |
| `/jugadores/nuevo` | GET | Formulario de alta |
| `/jugadores` | POST | Guarda un jugador nuevo |
| `/jugadores/{id}/editar` | GET | Formulario de edición |
| `/jugadores/{id}` | POST | Guarda los cambios |
| `/jugadores/{id}/estado` | POST | Cambio rápido de estado |
| `/jugadores/{id}/borrar` | POST | Borra un jugador |
| `/equipos` | GET | Listado de equipos y formulario de alta |
| `/equipos` | POST | Crea un equipo |
| `/equipos/{id}/borrar` | POST | Borra un equipo |

## Cómo comprobar que funciona
1. **Validación:** en "Nuevo jugador" pulsa Guardar con todo vacío → salen los errores.
2. **Dorsal repetido:** crea un jugador del Real Madrid con el dorsal 9 → sale el aviso.
3. **Filtros y paginación:** busca "williams" y cambia de página → el filtro se mantiene.
4. **Cambio de estado:** cambia a Courtois a "Lesionado" → la etiqueta cambia de color.
5. **Error 404:** entra en http://localhost:8080/jugadores/9999/editar
6. **Error 409:** en Equipos, borra el Real Madrid → sale la página de conflicto.
7. **Borrado correcto:** en Equipos, borra el Real Betis → se borra sin problema.
8. **Persistencia:** para la app, vuelve a arrancarla → los cambios siguen ahí.
9. **Sin N+1:** con la consola abierta, carga el listado → solo salen 2 consultas.

## Pruebas manuales realizadas
| Prueba | Resultado |
|---|---|
| Arrancar con la BD vacía | Se crean las tablas y se cargan los datos |
| Reiniciar la aplicación | Los datos se mantienen y no se duplican |
| Paginar y ordenar | Se mantienen los filtros |
| Formulario con errores | Salen los mensajes y se conservan los datos |
| Editar un jugador | Los cambios se guardan |
| Cambiar el estado | Cambia en la BD y en la etiqueta |
| `/jugadores/9999/editar` | Página 404 personalizada |
| Borrar Real Betis / Real Madrid | El Betis se borra, el Madrid da 409 |
| Consola SQL al listar | Solo 2 consultas (SELECT + COUNT), sin N+1 |

## Checklist de requisitos

### Configuración y persistencia
- [x] Conexión a MySQL con variables de entorno (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`), sin contraseñas en Git
- [x] `spring.jpa.hibernate.ddl-auto=update`: las tablas se crean a partir de las entidades
- [x] `spring.jpa.show-sql=true` y `format_sql=true` para ver el SQL en consola
- [x] `spring.jpa.open-in-view=false`
- [x] Carga inicial de datos con `CommandLineRunner` (`CargaDatos`) sin duplicar al reiniciar

### Modelo de datos (entidades JPA)
- [x] Entidad principal `Jugador` y entidad padre `Equipo`
- [x] Relación 1:N `Equipo` → `Jugador` (`@OneToMany` / `@ManyToOne(fetch = LAZY)`)
- [x] Relación N:M `Equipo` ↔ `Competicion` con tabla intermedia `equipo_competicion`
- [x] Métodos helper para mantener los dos lados de la N:M (`addCompeticion` / `removeCompeticion`)
- [x] Enums guardados como texto (`@Enumerated(EnumType.STRING)`): `EstadoJugador` y `Posicion`
- [x] Fecha con `LocalDate` (columna `DATE`)
- [x] Restricciones únicas: dorsal por equipo, nombre de equipo, competición + temporada
- [x] Sin `@Data` de Lombok en entidades con relaciones (evita bucles en `toString`/`hashCode`)

### Repositorios
- [x] Repositorios con `JpaRepository`
- [x] Derived Queries (`existsByEquipoIdAndDorsal`, `findAllByOrderByNombreAsc`, `existsByNombreIgnoreCase`)
- [x] `@Query` JPQL con proyección a DTO (`JugadorListadoDto`, `EquipoResumenDto`)
- [x] `countQuery` propia para la paginación
- [x] Sin problema N+1 en el listado (JOIN + DTO → 2 consultas)

### Servicios
- [x] Capa de servicio con toda la lógica de negocio
- [x] `@Transactional` en escrituras y `@Transactional(readOnly = true)` en lecturas
- [x] Actualización por *dirty checking* (sin llamar a `save()`)
- [x] Relaciones LAZY leídas dentro de la transacción (sin `LazyInitializationException`)
- [x] Inyección de dependencias por constructor

### Controladores y vistas
- [x] Los controladores solo llaman a servicios, nunca a repositorios
- [x] DTOs de formulario (`JugadorFormulario`, `EquipoFormulario`), no se usa la entidad en el formulario
- [x] Validación con Jakarta Validation (`@Valid` + `BindingResult`) y mensajes en el formulario
- [x] Validación de negocio: dorsal repetido en el mismo equipo y nombre de equipo repetido
- [x] Patrón POST/Redirect/GET con mensajes flash
- [x] Borrados y cambios de estado siempre por POST
- [x] Listado paginado, ordenable por columnas y con filtros (texto, equipo, estado)
- [x] Los filtros, la página y el orden se mantienen al paginar, ordenar y tras las acciones rápidas
- [x] Plantillas Thymeleaf con fragmentos reutilizables (`fragmentos.html`)

### Manejo de errores
- [x] Excepción propia `RecusoNoEncontrado` para ids que no existen
- [x] `@ControllerAdvice` global (`ManejadorErrores`)
- [x] Página 404 personalizada
- [x] Página 409 cuando la BD rechaza la operación (`DataIntegrityViolationException`)

## Checklist de depuración

### Repositorio (`JugadorRepositorio`)
- [x] Pila usada: Spring Data JPA → Hibernate → driver JDBC de MySQL
- [x] Con `show-sql=true`, al cargar una página del listado solo salen 2 consultas (SELECT con JOIN + COUNT)
- [x] Al filtrar y cambiar de página, el total de jugadores y de páginas es correcto
- [x] Se combinan una `@Query` JPQL con DTO y una Derived Query

### Servicio (`JugadorServicio`)
- [x] Breakpoint en `cambiarEstado()`: al terminar el método sale el UPDATE sin llamar a `save()` (*dirty checking*)
- [x] Breakpoint en `obtenerParaEditar()`: el equipo (LAZY) se lee dentro de la transacción, sin `LazyInitializationException`
- [x] Patrón aplicado: capa de servicio + inyección por constructor + responsabilidad única

### Controlador (`ControladorJugador`)
- [x] Breakpoint en `crear()` con el formulario vacío: `hasErrors()` es `true`, vuelve al formulario con los mensajes y los desplegables cargados
- [x] Dorsal repetido (Real Madrid, dorsal 9): sale "Este dorsal ya lo tiene otro jugador"
- [x] En la pestaña Network del navegador, al guardar bien responde 302 (POST/Redirect/GET)
- [x] `GET /jugadores/9999/editar` muestra la página 404
- [x] Patrón aplicado: MVC sin acceso a repositorios + DTO de entrada

### Manejo de errores (`ManejadorErrores`)
- [x] Breakpoint en `conflicto()`: al borrar el Real Madrid (tiene jugadores) se captura `DataIntegrityViolationException` y sale la página con HTTP 409
- [x] Borrar el Real Betis (sin jugadores) funciona y redirige con 302
- [x] `/jugadores/9999/editar` lanza `RecusoNoEncontrado` y sale el 404

## Autor
Ismael Abdellatifi Castillo — DAW, IES Velázquez