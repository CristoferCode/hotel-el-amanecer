# Hotel El Amanecer · Sistema de reservas

Proyecto final de **Desarrollo de Servicios Web (IDAT)**.
Backend REST en **JHipster** (Spring Boot + JWT + H2) y frontend en **Blazor** (`frontend-blazor/`).

El sistema cubre el caso de uso completo de los tres perfiles:

| Perfil | Qué puede hacer |
|---|---|
| **Cliente** (`ROLE_CLIENTE`) | Registrarse con código de verificación, buscar disponibilidad, reservar (con cupón), pagar, descargar comprobante PDF + QR, ver y cancelar sus reservas |
| **Recepcionista** (`ROLE_RECEPCIONISTA`) | Escanear el QR, validar el documento, registrar llegada (ACTIVA / OCUPADA) y salida (CERRADA / LIMPIEZA) con recálculo si el huésped se va antes, reservar en mostrador, editar reservas, cambiar de habitación (con descuento por incidencia), reportar incidencias y gestionar la limpieza |
| **Administrador** (`ROLE_ADMIN`) | Panel general, habitaciones, promociones, reservas, pagos, usuarios y reportes |

## 1. Requisitos

- Java 21 o superior
- .NET 10 SDK (para el frontend Blazor)
- Node.js solo si se quiere usar la interfaz Angular que trae JHipster

## 2. Cómo levantar el proyecto

```bash
# 1) Backend (en la carpeta del proyecto) → http://localhost:9999
./mvnw            # Windows: mvnw.cmd

# 2) Frontend Blazor (en otra terminal) → http://localhost:5200
cd frontend-blazor
dotnet run
```

En Visual Studio basta con abrir `frontend-blazor/HotelAmanecer.slnx` (doble clic) y presionar **F5**.
El frontend llama al backend en `http://localhost:9999` (`frontend-blazor/appsettings.json` → `Api:BaseUrl`).

La base de datos es **H2 en disco** (`target/h2db`). Liquibase crea las tablas y carga los datos iniciales
la primera vez que se levanta el backend. Consola H2: http://localhost:9999/h2-console
(URL JDBC `jdbc:h2:file:./target/h2db/db/elhotelamanecer`, usuario `elHotelAmanecer`, sin contraseña).

## 3. Usuarios de prueba y se Puede Crear Nuevos Usuarios

| Perfil | Usuario | Contraseña |
|---|---|---|
 * Administrador / `admin`/`admin`, 
 * Recepcionista / `recepcion@hotelamanecer.pe  `/`Recepcion123`, 
 * Cliente       / `cliente@hotelamanecer.pe    `/`Cliente123`,
 * Cliente       / `valeria.ramos@gmail.com     `/`Cliente123`,
 * Cliente       / `diego.huaman@gmail.com      `/`Cliente123`,
 * Cliente       / `maria.castillo@hotmail.com  `/`Cliente123`,
 * Cliente       / `andres.salazar@outlook.com` `/`Cliente123`,

Las contraseñas se guardan cifradas con BCrypt en la tabla `jhi_user` de JHipster; los perfiles están en
`jhi_authority` / `jhi_user_authority`. La sesión de Blazor se cierra sola a los 5 minutos (`Settings.cs`).

### Modelo de usuarios: `jhi_user` + tabla anexa `usuario`

El **login, la contraseña y los perfiles** usan solo las tablas estándar de JHipster:

| Tabla | Qué guarda |
|---|---|
| `jhi_user` | Login, contraseña **cifrada con BCrypt** (`password_hash`), nombre, apellido, correo y si la cuenta está activa |
| `jhi_authority` | Perfiles: `ROLE_ADMIN`, `ROLE_RECEPCIONISTA`, `ROLE_CLIENTE`, `ROLE_USER` |
| `jhi_user_authority` | Relación muchos a muchos usuario ↔ perfil |

La tabla `usuario` del modelo **no es una segunda tabla de usuarios**: es una **tabla anexa** a `jhi_user`
(relación uno a uno `usuario.user_id → jhi_user.id`) con los datos del huésped que JHipster no trae:

- documento de identidad (`documento_persona`: DNI, CE o pasaporte) y celular (`telefono_persona`),
- estado de la cuenta para el hotel (`ACTIVO`, `INACTIVO`, `BLOQUEADO`) e intentos fallidos,
- y las relaciones del negocio: reservas e incidencias del huésped.

**`usuario` no tiene contraseña** y la API nunca devuelve `password_hash` (`@JsonIgnore`). Nombre, apellido
y correo se copian del registro al crear la cuenta para mostrarlos en las listas del hotel sin consultar
`jhi_user` en cada búsqueda; la autenticación siempre se valida contra `jhi_user`.
`usuario_temporal` + `correo_validacion` guardan el registro **antes** de verificar el correo (código de 6 dígitos);
al verificarlo se activa la cuenta en `jhi_user`.

Datos iniciales: 10 habitaciones (101 a 302, una en mantenimiento), 3 promociones
(`BIENVENIDA10`, `ESTANCIA3`, `GRUPO4`) y un historial de reservas cerradas para los reportes
(`src/main/resources/config/liquibase/changelog/20261124120000_datos_iniciales_hotel.xml`).

**Datos de demostración** (indicación del docente del 30/11: unos cinco registros por tabla, coherentes entre sí),
en `changelog/20261201100000_datos_demostracion.xml`. Con la base recién creada quedan:

| Tabla | Registros | Detalle |
|---|---|---|
| `jhi_user` / `usuario` | 8 / 6 | admin, user, recepcionista y 5 clientes; cada cliente con su fila en `usuario` |
| `documento_persona` / `telefono_persona` | 6 / 6 | DNI (y un carné de extranjería) y celular de cada persona |
| `usuario_temporal` / `correo_validacion` | 5 / 5 | Registro web de los clientes, ya `VERIFICADO` (códigos vencidos) |
| `habitacion` / `promocion` | 10 / 3 | Habitaciones de 1 a 5 huéspedes y los 3 cupones |
| `reserva` | 11 | 9 `CERRADA` y 2 `CANCELADA`, todas en fechas pasadas (no bloquean habitaciones) |
| `pago` / `comprobante` | 9 / 9 | Un pago exitoso (Tarjeta, Yape, Plin o Transferencia) y un comprobante por cada reserva pagada |
| `reporte_incidencia` | 5 | Una de cada tipo y estado: `EN_PROCESO`, `RESUELTO`, `PENDIENTE`, `RECHAZADO` |

Los importes cuadran con las reglas del sistema (noches × precio − cupón) y cada changeSet se omite solo
si sus ids ya existen, así no choca con una base que ya tiene datos.

## 4. Estados

| Reserva | Significado |
|---|---|
| `PENDIENTE_PAGO` | Guardada, falta pagar (se cancela sola si no se paga en 24 h) |
| `CONFIRMADA` | Pago exitoso: se genera comprobante PDF + QR y se envía por correo |
| `ACTIVA` | Recepción registró el ingreso |
| `CERRADA` | Recepción registró la salida |
| `CANCELADA` | Anulada por el cliente o por falta de pago |

| Habitación | Significado |
|---|---|
| `DISPONIBLE` | Lista para reservar |
| `OCUPADA` | Con huésped (check-in) |
| `LIMPIEZA` | Después de la salida; vuelve a DISPONIBLE al terminar el tiempo de preparación |
| `MANTENIMIENTO` | Fuera de servicio (no aparece en la búsqueda) |

## 5. Endpoints del hotel

Todos usan JWT: primero `POST /api/authenticate` con `{"username":"...","password":"..."}` y luego la cabecera
`Authorization: Bearer <id_token>`.

### Registro (público)
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/registro` | Crea la cuenta (inactiva) y envía un código de 6 dígitos al correo (vence en 15 min) |
| POST | `/api/registro/verificar` | `{correo, codigo}` → activa la cuenta (máx. 5 intentos) |
| POST | `/api/registro/reenviar` | `{correo}` → genera un nuevo código |

### Cliente (`ROLE_CLIENTE`)
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/cliente/disponibilidad?entrada=2026-12-20&salida=2026-12-22&huespedes=4` | Habitaciones libres en esas fechas, sin mantenimiento y **con la capacidad justa** (igual a los huéspedes; si no hay, la menor que alcance) |
| GET | `/api/cliente/calendario?desde=&dias=` · `/api/cliente/promociones?entrada=&salida=&huespedes=` | Calendario de disponibilidad y cupones aplicables |
| POST | `/api/cliente/reservas/cotizar` | Calcula noches × precio − descuento sin guardar. La hora de llegada y de salida es libre (HH:mm) |
| POST | `/api/cliente/reservas` | Guarda la reserva → `PENDIENTE_PAGO` (código `RES-AAAAMMDD-0001`) |
| GET | `/api/cliente/reservas` | Mis reservas |
| POST | `/api/cliente/reservas/{id}/pagar` | `{metodoPago, numeroOperacion}` → `CONFIRMADA` + comprobante + correo. Si el personal le agregó noches a una reserva ya pagada, paga **solo el saldo** (`montoPagado` y `saldoPendiente` vienen en `GET /api/cliente/reservas`) |
| POST | `/api/cliente/reservas/{id}/cancelar` | Cancela (hasta un día antes del ingreso) |
| GET | `/api/cliente/reservas/{id}/comprobante` | Comprobante PDF |
| GET | `/api/cliente/reservas/{id}/qr` | QR en PNG (contiene el código de reserva) |

### Recepción (`ROLE_RECEPCIONISTA` o `ROLE_ADMIN`)
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/recepcion/resumen-dia` | Reporte del día: llegadas, salidas, habitaciones e incidencias abiertas |
| GET | `/api/recepcion/llegadas?texto=` · `/api/recepcion/salidas?texto=` | Reservas por llegar (CONFIRMADAS) y huéspedes alojados (ACTIVAS), con buscador |
| GET | `/api/recepcion/reservas/{codigo}` | Busca la reserva leída del QR |
| POST | `/api/recepcion/leer-qr` | `{imagenBase64}` → decodifica un QR desde una foto |
| POST | `/api/recepcion/check-in` | `{codigoReserva, numeroDocumento}` → `ACTIVA`, habitación `OCUPADA` |
| GET | `/api/recepcion/salidas/{codigo}/liquidacion` | Liquidación antes de la salida: noches usadas, importe y descuentos prorrateados, pagado y saldo (devolver o cobrar) |
| POST | `/api/recepcion/check-out` | `{codigoReserva}` → `CERRADA`, habitación `LIMPIEZA`. Si sale antes, la reserva queda con las noches usadas y el importe recalculado |
| GET | `/api/recepcion/habitaciones` | Estado de todas las habitaciones |
| POST | `/api/recepcion/habitaciones/{id}/iniciar-limpieza` | DISPONIBLE → LIMPIEZA |
| POST | `/api/recepcion/habitaciones/{id}/terminar-limpieza` | LIMPIEZA → DISPONIBLE |
| GET | `/api/recepcion/reservas/{codigo}/comprobante` | Comprobante PDF de la reserva |
| POST | `/api/recepcion/incidencias` | `{tipoIncidencia, mensaje, habitacionId?}`. Si la habitación está ocupada, se enlaza a la reserva y al cliente |
| GET | `/api/recepcion/incidencias` | Incidencias con cliente, reserva y habitación |

### Mostrador: reservas (`ROLE_RECEPCIONISTA` o `ROLE_ADMIN`) · `/api/recepcion/mostrador`
La **reserva es la entidad principal**: desde aquí se mueve, se edita y se cobra.

| Método | Ruta | Descripción |
|---|---|---|
| GET / POST | `/clientes` | Buscar clientes · registrar un cliente nuevo que llega sin cuenta |
| GET | `/disponibilidad`, `/calendario`, `/promociones` | Igual que el cliente, pero **sin filtro de capacidad** (el personal puede usar cualquier habitación) |
| POST | `/reservas/cotizar` · `/reservas` | Cotizar y reservar a nombre de un cliente (opcionalmente con pago) |
| GET | `/reservas?texto=&estado=` | Todas las reservas con buscador |
| **PUT** | `/reservas/{id}` | **Editar** fechas, horas y huéspedes `{fechaEntrada, horaEntrada, fechaSalida, horaSalida, cantidadHuespedes, motivo}`. Se mantiene la tarifa por noche acordada; si ya pagó, se anota cuánto cobrar o devolver |
| **PUT** | `/reservas/{id}/habitacion` | **Cambiar de habitación** `{habitacionId, incidenciaId?, tipoDescuento?, valorDescuento?, motivo?}`. La incidencia queda RESUELTA y el descuento (PORCENTAJE o MONTO_FIJO) se resta del importe |
| POST | `/reservas/{id}/pagar` · `/reservas/{id}/cancelar` | Cobrar (Tarjeta `PT-`, Yape `PY-`, Plin `PP-`) o cancelar. Si la reserva ya está pagada y se le agregaron noches, cobra **solo el saldo** pendiente (`saldoPendiente`) como un pago adicional |

Cada edición, cambio de habitación o salida anticipada queda en el campo `observacion` de la reserva
(fecha, qué cambió, motivo, importe y quién lo hizo).

### Administrador (`ROLE_ADMIN`)
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/admin/hotel/dashboard` | Totales de reservas por estado, habitaciones por estado, ingresos y % de ocupación |
| GET | `/api/admin/hotel/reportes?anio=2026` | Reservas e ingresos por mes, habitaciones más reservadas |
| GET | `/api/admin/hotel/clientes?texto=` | Usuarios con documento, perfil y cantidad de reservas |
| GET | `/api/admin/hotel/pagos?texto=&metodo=&desde=&hasta=` | Pagos realizados |
| POST | `/api/admin/hotel/usuarios` | Crear usuario (cliente, recepcionista o administrador) en `jhi_user` |
| PUT | `/api/admin/hotel/usuarios/{id}/perfil` · `/estado` | Cambiar perfil · activar o bloquear |
| GET · PUT | `/api/admin/hotel/incidencias` · `/incidencias/{id}/estado` | Ver y atender incidencias (EN_PROCESO, RESUELTO, RECHAZADO) |
| CRUD | `/api/habitacions`, `/api/promocions`, `/api/reservas`, `/api/pagos`… | Entidades generadas por JHipster (solo ADMIN; las habitaciones se pueden leer con cualquier perfil) |

Errores: las reglas de negocio responden **400** con el motivo en `detail`, un recurso ajeno **403**; sin token, con credenciales incorrectas o con una cuenta que aún no verificó su correo **401**.

## 6. Procesos automáticos

`HotelTareasProgramadas.java` (Spring `@Scheduled`):
- Cada minuto: las habitaciones cuyo tiempo de limpieza terminó pasan a `DISPONIBLE`.
- Cada hora: recordatorios por correo **2 días** y **1 día** antes del ingreso (una sola vez por reserva).
- Cada 30 min: reservas `PENDIENTE_PAGO` con más de 24 h se cancelan para liberar la habitación.

Configuración en `application-dev.yml` → sección `hotel:` (minutos de limpieza, horas para pagar y
`mostrar-codigo`, que muestra el código de verificación en pantalla cuando no hay servidor de correo).
Para enviar correos reales, configurar `spring.mail` (host, puerto, usuario y contraseña SMTP).

## 7. Base de datos y pruebas

- **Script de las tablas:** `base-de-datos/hotel_amanecer_h2.sql` (H2, la que usa el proyecto) y
  `base-de-datos/hotel_amanecer_sqlserver.sql` (SQL Server). 15 tablas, 17 llaves foráneas y
  26 restricciones `CHECK` (rangos, estados válidos y fechas), generadas desde Liquibase.
  Las mismas restricciones se aplican a la base real con `changelog/20261124130000_restricciones_check.xml`;
  `changelog/20261129100000_ck_reserva_estado.xml` vuelve a crear la de estados de la reserva con comparaciones `OR` (ver sección 11).
- **Diagrama de entidades:** pegar `modelo.jdl` en https://start.jhipster.tech/jdl-studio/
- **Postman:** importar `postman/HotelAmanecer.postman_collection.json` y usar *Run collection*
  (en orden, con el backend en el puerto 9999). **87 peticiones en 8 carpetas** (126 pruebas `pm.test`), cada una con sus `pm.test`.
  La colección está pensada para ejecutarse **una vez sobre una base recién creada** (sin la carpeta `target`): crea reservas para hoy,
  hace check-in/check-out y deja habitaciones en limpieza, por lo que una segunda ejecución el mismo día encuentra las habitaciones ocupadas.
  Resultado de la ejecución final sobre base limpia: **126 aprobadas, 0 fallidas** (captura `01-runner-resumen.png`).

| Carpeta | Qué demuestra |
|---|---|
| 0. Autenticación (JWT) | Login de los tres perfiles; contraseña incorrecta → 401 |
| 1. Seguridad por perfil | Sin token → 401; un perfil usando endpoints de otro → 403 |
| 2. Registro con código | Cuenta inactiva hasta verificar el código; datos inválidos → 400 |
| 3. Cliente | Disponibilidad, cotizar con cupón, reservar, pagar, QR y PDF |
| 4. Recepción | Check-in con DNI, check-out y limpieza |
| 5. Administrador | Dashboard, reportes, pagos, reservas a nombre del cliente, validaciones del CRUD |
| 6. Correcciones del docente | Validaciones del registro, pagos, llegadas/salidas, incidencias y matriz de permisos |
| 7. Tercera revisión | Habitaciones de capacidad justa, hora libre, **editar reserva**, **cobro del saldo por noches agregadas** (lo paga el cliente; volver a pagar → 400), incidencia con cliente, **cambio de habitación con descuento** (saldo a favor que se devuelve por el mismo medio de pago), **liquidación y salida anticipada** |

### Evidencias de las pruebas

Después de ejecutar la colección, guardar las capturas en `postman/evidencias/` con estos nombres.
Cada captura demuestra lo indicado en la tabla:

| Captura | Qué se ve y qué demuestra |
|---|---|
| `01-runner-resumen.png` | Resultado del *Run collection* sobre una base recién creada: **126 pruebas, 126 aprobadas, 0 fallidas** |
| `02-login-jwt.png` | `POST /api/authenticate` devuelve el `id_token` (autenticación sin estado) |
| `03-sin-token-401.png` y `04-perfil-403.png` | Rutas protegidas: sin token 401; cliente en endpoint de administrador 403 |
| `05-editar-reserva.png` | `PUT /mostrador/reservas/{id}`: la reserva pasa de 3 a 4 noches con la misma tarifa (S/ 450 → S/ 600); la observación registra el cambio y queda `saldoPendiente` S/ 150 por cobrar (pagado S/ 450 con Plin) |
| `06-cambio-habitacion.png` | `PUT /mostrador/reservas/{id}/habitacion`: cambio de la habitación 103 a la 201 por la incidencia #4 con 10% de descuento (S/ 600 → S/ 540). La observación muestra el cobro del saldo con Yape y que se devuelven S/ 60 por el mismo medio de pago (`saldoPendiente` -60) |
| `07-liquidacion.png` | `GET /salidas/{codigo}/liquidacion`: salida anticipada (usó 1 de 4 noches); importe y descuento prorrateados (S/ 135), pagado S/ 600, a devolver S/ 465 |
| `08-h2-console.png` | Consulta en `http://localhost:9999/h2-console` a `reserva` y `jhi_user` (contraseña cifrada) |

## 8. Dónde está el código

```
src/main/java/com/mycompany/myapp/
  web/rest/hotel/      RegistroResource, ClienteHotelResource, RecepcionResource, MostradorResource,
                       AdminHotelResource, AdminReservaResource
  service/hotel/       RegistroService, ReservaClienteService (reservar, editar, cambiar habitación),
                       RecepcionService (llegada, salida, liquidación), IncidenciaService, AdminHotelService,
                       ComprobanteGenerator (PDF con OpenPDF + QR con ZXing), HotelCorreoService,
                       HotelTareasProgramadas, HotelException, dto/HotelDto
  repository/hotel/    Consultas de negocio (disponibilidad, reportes…)
  config/SecurityConfiguration.java   Reglas de acceso por perfil
frontend-blazor/       Interfaz por perfil (ver su README)
modelo.jdl             Modelo de entidades (JDL Studio)
```




