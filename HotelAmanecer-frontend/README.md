# Hotel Amanecer · Frontend Blazor

Frontend del proyecto final **Desarrollo de Servicios Web**, adaptado del proyecto guía
del docente (*BlazorApp1 menú superior*). Consume la API del backend JHipster
(se entrega en un archivo comprimido aparte).

## Requisitos

- .NET 10 SDK (Visual Studio 2026 o `dotnet` CLI)
- Backend JHipster iniciado en **http://localhost:9999** (`mvnw` en la carpeta del backend)

## Cómo ejecutar

1. Inicia el backend JHipster (puerto 9999).
2. Abre `HotelAmanecer.slnx` en Visual Studio y presiona **F5**
   (o en consola: `dotnet run` dentro de esta carpeta).
3. Entra con `admin` / `admin` (Administrador), `recepcion@hotelamanecer.pe` / `Recepcion123` (Recepcionista)
   o `cliente@hotelamanecer.pe` / `Cliente123` (Cliente).

La URL del backend se cambia en `appsettings.json` → `Api:BaseUrl`.

## Qué se adaptó de la guía

| Guía del docente | Hotel Amanecer |
|---|---|
| Login guarda el token pero no lo usa | `ApiService` envía `Authorization: Bearer {token}` en cada petición |
| Usuario sin perfiles | Lee el claim `auth` del JWT (ROLE_ADMIN, ROLE_RECEPCIONISTA, ROLE_CLIENTE) |
| Mismo menú para todos | Menú superior según perfil (`AuthorizeView Roles=...`) |
| RouteGuard: solo “con / sin sesión” | Además valida el perfil de cada página con `[RequiereRol(...)]` |
| URL fija en el código | `appsettings.json` → `Api:BaseUrl` |
| Páginas Counter / Weather | Páginas del hotel por perfil |

Se mantienen: expiración de sesión (`Settings.SessionTimeoutSeconds`, 5 min),
reloj de sesión, menú responsive y diseño del login (con colores del hotel).

## Estructura

```
Components/
  Models/       Entidades del modelo.jdl en C# (Habitacion, Reserva, Pago...) y enums
  Services/     AuthService (login JWT) y ApiService (GET/POST/PUT/DELETE con token)
  Security/     Roles, RequiereRol, RouteGuard, JwtAuthenticationStateProvider, reloj de sesión
  Shared/       EstadoBadge, Paginacion, EnConstruccion
  Layout/       Menú superior por perfil y cabecera con usuario conectado
  Pages/
    Admin/      Habitaciones (CRUD completo), Reservas (editar, cambiar habitación, cobrar),
                Nueva reserva en mostrador, Promociones, Pagos, Usuarios, Reportes
    Recepcion/  Llegada, Salida (con liquidación), Estado de habitaciones, Incidencias
    Cliente/    Reservar, Mis reservas
```

## Estado de los módulos

| Perfil | Página | Qué hace |
|---|---|---|
| Público | Registro (`/registro`) | Crear cuenta → código de 6 dígitos al correo → verificar. Validación en vivo que marca el error sin borrar lo escrito |
| Público | Recuperar (`/recuperar`) | Código al correo y nueva contraseña; "Reenviar código" limpia lo escrito |
| Cliente | Reservar | Fechas, hora libre de llegada y salida, huéspedes; solo habitaciones de capacidad justa; cupón; guardar (PENDIENTE_PAGO) |
| Cliente | Mis reservas | Pagar (Tarjeta, Yape, Plin), ver QR, descargar PDF, cancelar; ver lo pagado y el saldo, **Pagar saldo** por noches agregadas, saldo a favor que se devuelve por el mismo medio de pago |
| Recepcionista | Llegada | Escanear QR (lector USB, foto o código), validar documento, registrar ingreso; "Cancelar · buscar otra" |
| Recepcionista | Salida | Liquidación (salida anticipada, descuentos prorrateados, saldo a devolver o cobrar) y salida (habitación a LIMPIEZA) |
| Recepcionista | Habitaciones | Estado en vivo, tiempo de limpieza, terminar/iniciar limpieza |
| Recepcionista | Incidencias | Reportar por habitación; se enlaza al cliente y la reserva alojados; orden por cliente |
| Recepcionista y Administrador | Reservas | Buscar, cobrar, **Editar** (fechas, horas, huéspedes), **Habitación** (cambio con descuento por incidencia), **Cobrar saldo**, cancelar; nueva reserva en mostrador |
| Administrador | Inicio | Panel con totales de reservas, habitaciones, ingresos y ocupación |
| Administrador | Habitaciones, Promociones | CRUD completo |
| Administrador | Pagos, Usuarios | Consultas con filtros; crear usuarios, cambiar perfil, activar o bloquear |
| Administrador | Reportes | Reservas e ingresos por mes, habitaciones más reservadas |

Usuarios de prueba y se Puede Crear Nuevos Usuarios

| Perfil | Usuario | Contraseña |
|---|---|---|
 * Administrador / `admin`/`admin`, 
 * Recepcionista / `recepcion@hotelamanecer.pe  `/`Recepcion123`, 
 * Cliente       / `cliente@hotelamanecer.pe    `/`Cliente123`,
 * Cliente       / `valeria.ramos@gmail.com     `/`Cliente123`,
 * Cliente       / `diego.huaman@gmail.com      `/`Cliente123`,
 * Cliente       / `maria.castillo@hotmail.com  `/`Cliente123`,
 * Cliente       / `andres.salazar@outlook.com` `/`Cliente123`,

