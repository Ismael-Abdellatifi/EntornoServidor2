# Fuchebol Champagne — Gestión de jugadores

Proyecto de la Fase 2 de DAW: aplicación web con Spring Boot y persistencia en MySQL.
Es un módulo de mi proyecto intermodular **Fuchebol Champagne**.

## Tecnologías
- Java 23 · Spring Boot 4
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

## Autor
Ismael Abdellatifi Castillo — DAW, IES Velázquez