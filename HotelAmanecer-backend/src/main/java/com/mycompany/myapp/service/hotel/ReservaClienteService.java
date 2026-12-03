package com.mycompany.myapp.service.hotel;

import com.mycompany.myapp.domain.Comprobante;
import com.mycompany.myapp.domain.DocumentoPersona;
import com.mycompany.myapp.domain.Habitacion;
import com.mycompany.myapp.domain.Pago;
import com.mycompany.myapp.domain.Promocion;
import com.mycompany.myapp.domain.Reserva;
import com.mycompany.myapp.domain.Usuario;
import com.mycompany.myapp.domain.enumeration.EstadoHabitacion;
import com.mycompany.myapp.domain.enumeration.EstadoPago;
import com.mycompany.myapp.domain.enumeration.EstadoReserva;
import com.mycompany.myapp.domain.enumeration.EstadoUsuario;
import com.mycompany.myapp.domain.enumeration.TipoDescuento;
import com.mycompany.myapp.repository.PromocionRepository;
import com.mycompany.myapp.repository.hotel.ComprobanteHotelRepository;
import com.mycompany.myapp.repository.hotel.DocumentoHotelRepository;
import com.mycompany.myapp.repository.hotel.HabitacionHotelRepository;
import com.mycompany.myapp.repository.hotel.PagoHotelRepository;
import com.mycompany.myapp.repository.hotel.ReservaHotelRepository;
import com.mycompany.myapp.repository.hotel.UsuarioHotelRepository;
import com.mycompany.myapp.domain.ReporteIncidencia;
import com.mycompany.myapp.service.hotel.ComprobanteGenerator.DatosComprobante;
import com.mycompany.myapp.service.hotel.dto.HotelDto.AsignarHabitacionRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.Calendario;
import com.mycompany.myapp.service.hotel.dto.HotelDto.CalendarioHabitacion;
import com.mycompany.myapp.service.hotel.dto.HotelDto.CotizarRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.Cotizacion;
import com.mycompany.myapp.service.hotel.dto.HotelDto.EditarReservaRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.HabitacionDisponible;
import com.mycompany.myapp.service.hotel.dto.HotelDto.PagoRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.PromocionDisponible;
import com.mycompany.myapp.service.hotel.dto.HotelDto.ReservaResumen;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Pasos 3 a 9 del Cliente y reservas en mostrador (administrador y recepcionista):
 * búsqueda de disponibilidad y calendario → selección, horas y cupón → guardar (PENDIENTE_PAGO)
 * → pago (CONFIRMADA) → comprobante PDF + QR → correo de confirmación.
 */
@Service
@Transactional
public class ReservaClienteService {

    private static final int MAX_NOCHES = 30;
    private static final int MAX_DIAS_CALENDARIO = 31;

    private final ReservaHotelRepository reservaRepository;
    private final HabitacionHotelRepository habitacionRepository;
    private final UsuarioHotelRepository usuarioRepository;
    private final DocumentoHotelRepository documentoRepository;
    private final PromocionRepository promocionRepository;
    private final PagoHotelRepository pagoRepository;
    private final ComprobanteHotelRepository comprobanteRepository;
    private final ComprobanteGenerator generator;
    private final HotelCorreoService correoService;
    private final ReservaMapper mapper;
    private final IncidenciaService incidenciaService;

    public ReservaClienteService(
        ReservaHotelRepository reservaRepository,
        HabitacionHotelRepository habitacionRepository,
        UsuarioHotelRepository usuarioRepository,
        DocumentoHotelRepository documentoRepository,
        PromocionRepository promocionRepository,
        PagoHotelRepository pagoRepository,
        ComprobanteHotelRepository comprobanteRepository,
        ComprobanteGenerator generator,
        HotelCorreoService correoService,
        ReservaMapper mapper,
        IncidenciaService incidenciaService
    ) {
        this.reservaRepository = reservaRepository;
        this.habitacionRepository = habitacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.documentoRepository = documentoRepository;
        this.promocionRepository = promocionRepository;
        this.pagoRepository = pagoRepository;
        this.comprobanteRepository = comprobanteRepository;
        this.generator = generator;
        this.correoService = correoService;
        this.mapper = mapper;
        this.incidenciaService = incidenciaService;
    }

    // ------------------------------------------------------------------
    // 3 y 4. Búsqueda de disponibilidad y calendario
    // ------------------------------------------------------------------

    /**
     * Búsqueda del CLIENTE: solo habitaciones con la capacidad justa para los huéspedes.
     * Se muestran las de capacidad igual a la cantidad de huéspedes; si no hay ninguna libre,
     * las de la menor capacidad que alcance (ej. 3 huéspedes sin habitación triple → las de 4).
     * Así 4 huéspedes no ven una habitación para 5.
     * El administrador y el recepcionista usan buscarDisponibles (todas), porque pueden mover la reserva a cualquier habitación.
     */
    @Transactional(readOnly = true)
    public List<HabitacionDisponible> buscarDisponiblesParaCliente(LocalDate entrada, LocalDate salida, int huespedes) {
        List<HabitacionDisponible> todas = buscarDisponibles(entrada, salida, huespedes);
        int menor = todas.stream().mapToInt(HabitacionDisponible::capacidad).min().orElse(0);
        return todas.stream().filter(h -> h.capacidad() == menor).toList();
    }

    @Transactional(readOnly = true)
    public List<HabitacionDisponible> buscarDisponibles(LocalDate entrada, LocalDate salida, int huespedes) {
        int noches = validarFechas(entrada, salida, huespedes);
        Set<Long> ocupadas = new HashSet<>(reservaRepository.findHabitacionesOcupadas(entrada, salida, HotelSoporte.ESTADOS_QUE_OCUPAN));
        boolean ingresaHoy = entrada.equals(HotelSoporte.hoy());

        return habitacionRepository
            .findAllByOrderByNumeroAsc()
            .stream()
            .filter(h -> h.getCapacidad() != null && h.getCapacidad() >= huespedes)
            .filter(h -> h.getEstado() != EstadoHabitacion.MANTENIMIENTO)
            .filter(h -> !(ingresaHoy && h.getEstado() == EstadoHabitacion.OCUPADA))
            .filter(h -> !ocupadas.contains(h.getId()))
            .sorted(Comparator.comparing(Habitacion::getPrecioPorNoche).thenComparing(Habitacion::getNumero))
            .map(h ->
                new HabitacionDisponible(
                    h.getId(),
                    h.getNumero(),
                    h.getTipoHabitacion(),
                    h.getCapacidad(),
                    h.getPrecioPorNoche(),
                    noches,
                    h.getPrecioPorNoche().multiply(BigDecimal.valueOf(noches))
                )
            )
            .toList();
    }

    /** Días ocupados de cada habitación entre desde y desde + dias (máx. 31 días). */
    @Transactional(readOnly = true)
    public Calendario calendario(LocalDate desdeSolicitado, Integer diasSolicitados) {
        LocalDate desde = desdeSolicitado == null || desdeSolicitado.isBefore(HotelSoporte.hoy()) ? HotelSoporte.hoy() : desdeSolicitado;
        int dias = diasSolicitados == null ? 14 : Math.max(1, Math.min(MAX_DIAS_CALENDARIO, diasSolicitados));
        LocalDate hasta = desde.plusDays(dias);

        Map<Long, Set<LocalDate>> ocupados = new HashMap<>();
        for (Reserva r : reservaRepository.findQueSeCruzan(desde, hasta, HotelSoporte.ESTADOS_QUE_OCUPAN)) {
            Set<LocalDate> set = ocupados.computeIfAbsent(r.getHabitacion().getId(), k -> new TreeSet<>());
            for (LocalDate d = r.getFechaEntrada(); d.isBefore(r.getFechaSalida()); d = d.plusDays(1)) {
                if (!d.isBefore(desde) && d.isBefore(hasta)) {
                    set.add(d);
                }
            }
        }

        List<LocalDate> listaDias = new ArrayList<>();
        for (LocalDate d = desde; d.isBefore(hasta); d = d.plusDays(1)) {
            listaDias.add(d);
        }
        List<CalendarioHabitacion> habitaciones = habitacionRepository
            .findAllByOrderByNumeroAsc()
            .stream()
            .map(h ->
                new CalendarioHabitacion(
                    h.getId(),
                    h.getNumero(),
                    h.getTipoHabitacion(),
                    h.getCapacidad(),
                    h.getPrecioPorNoche(),
                    h.getEstado(),
                    new ArrayList<>(ocupados.getOrDefault(h.getId(), Set.of()))
                )
            )
            .toList();
        return new Calendario(desde, hasta.minusDays(1), listaDias, habitaciones);
    }

    /** Promociones activas para que el cliente elija; indica si cumple las condiciones y cuánto ahorra. */
    @Transactional(readOnly = true)
    public List<PromocionDisponible> promocionesDisponibles(LocalDate entrada, LocalDate salida, Integer huespedes, Long habitacionId) {
        int noches = entrada != null && salida != null && salida.isAfter(entrada) ? (int) ChronoUnit.DAYS.between(entrada, salida) : 0;
        int personas = huespedes == null ? 1 : huespedes;
        BigDecimal subtotal = habitacionId == null
            ? null
            : habitacionRepository
                .findById(habitacionId)
                .map(h -> h.getPrecioPorNoche().multiply(BigDecimal.valueOf(noches)))
                .orElse(null);
        LocalDate referencia = entrada == null ? HotelSoporte.hoy() : entrada;

        return promocionRepository
            .findAll()
            .stream()
            .filter(p -> Boolean.TRUE.equals(p.getActivo()) && !p.getFechaFin().isBefore(HotelSoporte.hoy()))
            .map(p -> {
                String motivo = motivoNoAplica(p, referencia, noches, personas);
                BigDecimal descuento = motivo == null && subtotal != null ? calcularDescuento(p, subtotal) : null;
                return new PromocionDisponible(
                    p.getCodigoPromocion(),
                    p.getDescripcion(),
                    p.getCategoria(),
                    p.getTipoDescuento(),
                    p.getValorDescuento(),
                    p.getMinNoches(),
                    p.getMinHuespedes(),
                    p.getFechaFin(),
                    motivo == null,
                    motivo,
                    descuento
                );
            })
            .sorted(Comparator.comparing((PromocionDisponible p) -> !p.aplicable()).thenComparing(PromocionDisponible::codigoPromocion))
            .toList();
    }

    // ------------------------------------------------------------------
    // 5. Selección y cálculo (noches × precio − descuento = importe total)
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public Cotizacion cotizar(CotizarRequest req) {
        int noches = validarFechas(req.fechaEntrada(), req.fechaSalida(), req.cantidadHuespedes());
        String[] horas = HotelSoporte.validarHoras(req.horaEntrada(), req.horaSalida());
        Habitacion h = habitacionRepository
            .findById(req.habitacionId())
            .orElseThrow(() -> HotelSoporte.noEncontrado("La habitación seleccionada no existe."));
        validarHabitacion(h, req);

        BigDecimal subtotal = h.getPrecioPorNoche().multiply(BigDecimal.valueOf(noches)).setScale(2, RoundingMode.HALF_UP);
        Promocion promocion = buscarPromocion(req.codigoPromocion(), req.fechaEntrada(), noches, req.cantidadHuespedes());
        BigDecimal descuento = calcularDescuento(promocion, subtotal);

        return new Cotizacion(
            h.getId(),
            h.getNumero(),
            h.getTipoHabitacion(),
            req.fechaEntrada(),
            horas[0],
            req.fechaSalida(),
            horas[1],
            noches,
            req.cantidadHuespedes(),
            h.getPrecioPorNoche(),
            subtotal,
            promocion == null ? null : promocion.getCodigoPromocion(),
            promocion == null ? null : promocion.getDescripcion(),
            descuento,
            subtotal.subtract(descuento)
        );
    }

    // ------------------------------------------------------------------
    // 6. Guardar reserva → PENDIENTE_PAGO
    // ------------------------------------------------------------------

    public ReservaResumen crearReserva(String login, CotizarRequest req) {
        return crearReservaPara(clienteActivo(login), req, login);
    }

    /** Reserva en mostrador o por teléfono: la registra el administrador o el recepcionista a nombre de un cliente. */
    public ReservaResumen crearReservaComoAdmin(String staffLogin, Long clienteId, CotizarRequest req) {
        Usuario cliente = usuarioRepository.findById(clienteId).orElseThrow(() -> HotelSoporte.noEncontrado("El cliente no existe."));
        if (cliente.getEstado() != EstadoUsuario.ACTIVO) {
            throw HotelSoporte.error("La cuenta de " + HotelSoporte.nombreCompleto(cliente) + " no está activa.");
        }
        return crearReservaPara(cliente, req, staffLogin);
    }

    private ReservaResumen crearReservaPara(Usuario usuario, CotizarRequest req, String login) {
        Cotizacion cot = cotizar(req);
        Habitacion h = habitacionRepository.findById(req.habitacionId()).orElseThrow();
        Instant ahora = Instant.now();

        Reserva r = new Reserva();
        r.setCodigoReserva(siguienteCodigo("RES"));
        r.setFechaEntrada(cot.fechaEntrada());
        r.setHoraEntrada(cot.horaEntrada());
        r.setFechaSalida(cot.fechaSalida());
        r.setHoraSalida(cot.horaSalida());
        r.setCantidadHuespedes(cot.cantidadHuespedes());
        r.setCantidadNoches(cot.cantidadNoches());
        r.setDescuentoAplicado(cot.descuento());
        r.setImporteTotal(cot.importeTotal());
        r.setEstado(EstadoReserva.PENDIENTE_PAGO);
        r.setRecordatorio2DiasEnviado(false);
        r.setRecordatorio1DiaEnviado(false);
        r.setUsuario(usuario);
        r.setHabitacion(h);
        if (cot.codigoPromocion() != null) {
            promocionRepository
                .findAll()
                .stream()
                .filter(p -> p.getCodigoPromocion().equalsIgnoreCase(cot.codigoPromocion()))
                .findFirst()
                .ifPresent(r::setPromocion);
        }
        r.setUsuarioCreacion(login);
        r.setFechaCreacion(ahora);
        r = reservaRepository.save(r);
        return mapper.resumen(r);
    }

    // ------------------------------------------------------------------
    // 7. Mis reservas / reservas en mostrador
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<ReservaResumen> misReservas(String login) {
        return mapper.resumenes(reservaRepository.findDelCliente(login));
    }

    /** Todas las reservas (administrador y recepcionista) filtradas por texto libre y estado. */
    @Transactional(readOnly = true)
    public List<ReservaResumen> reservasMostrador(String texto, EstadoReserva estado) {
        return mapper
            .resumenes(reservaRepository.findTodasConDetalle())
            .stream()
            .filter(r -> estado == null || r.estado() == estado)
            .filter(r -> HotelSoporte.coincide(r, texto))
            .toList();
    }

    /**
     * Asignar / cambiar la habitación de una reserva (administrador y recepcionista).
     * Si se indica una incidencia, queda RESUELTA y enlazada a la reserva. Si se indica un descuento
     * (porcentaje o monto fijo), se resta del importe total y todo queda anotado en "observacion".
     */
    public ReservaResumen cambiarHabitacion(String staffLogin, Long reservaId, AsignarHabitacionRequest req) {
        Long habitacionId = req.habitacionId();
        BigDecimal valorDescuento = req.valorDescuento() == null ? BigDecimal.ZERO : req.valorDescuento();
        if (valorDescuento.signum() > 0 && req.tipoDescuento() == null) {
            throw HotelSoporte.error("Indica si el descuento es por porcentaje o por monto fijo.");
        }
        if (req.tipoDescuento() == TipoDescuento.PORCENTAJE && valorDescuento.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw HotelSoporte.error("El porcentaje de descuento no puede ser mayor a 100%.");
        }
        Reserva r = reservaPorId(reservaId);
        EstadoReserva estado = r.getEstado();
        if (estado != EstadoReserva.PENDIENTE_PAGO && estado != EstadoReserva.CONFIRMADA && estado != EstadoReserva.ACTIVA) {
            throw HotelSoporte.error("Solo se puede cambiar la habitación de reservas pendientes, confirmadas o activas.");
        }
        Habitacion nueva = habitacionRepository
            .findById(habitacionId)
            .orElseThrow(() -> HotelSoporte.noEncontrado("La habitación no existe."));
        Habitacion anterior = r.getHabitacion();
        if (anterior != null && anterior.getId().equals(nueva.getId())) {
            throw HotelSoporte.error("La reserva ya tiene asignada la habitación " + nueva.getNumero() + ".");
        }
        if (nueva.getCapacidad() < r.getCantidadHuespedes()) {
            throw HotelSoporte.error("La habitación " + nueva.getNumero() + " tiene capacidad para " + nueva.getCapacidad() + " persona(s).");
        }
        if (nueva.getEstado() == EstadoHabitacion.MANTENIMIENTO) {
            throw HotelSoporte.error("La habitación " + nueva.getNumero() + " está en mantenimiento.");
        }
        long cruces = reservaRepository.contarCrucesExcepto(
            nueva.getId(),
            r.getId(),
            r.getFechaEntrada(),
            r.getFechaSalida(),
            HotelSoporte.ESTADOS_QUE_OCUPAN
        );
        if (cruces > 0) {
            throw HotelSoporte.error("La habitación " + nueva.getNumero() + " ya está reservada en esas fechas.");
        }
        Instant ahora = Instant.now();
        if (estado == EstadoReserva.ACTIVA) {
            if (nueva.getEstado() != EstadoHabitacion.DISPONIBLE) {
                throw HotelSoporte.error("El huésped ya está alojado: la habitación " + nueva.getNumero() + " debe estar DISPONIBLE.");
            }
            anterior.setEstado(EstadoHabitacion.LIMPIEZA);
            anterior.setFechaFinLimpieza(ahora.plus(5, ChronoUnit.MINUTES));
            nueva.setEstado(EstadoHabitacion.OCUPADA);
        }
        r.setHabitacion(nueva);
        // Si aún no pagó, el importe se recalcula con la tarifa de la nueva habitación.
        if (estado == EstadoReserva.PENDIENTE_PAGO) {
            BigDecimal subtotal = nueva.getPrecioPorNoche().multiply(BigDecimal.valueOf(r.getCantidadNoches())).setScale(2, RoundingMode.HALF_UP);
            BigDecimal descuento = calcularDescuento(r.getPromocion(), subtotal);
            r.setDescuentoAplicado(descuento);
            r.setImporteTotal(subtotal.subtract(descuento));
        }

        // Descuento adicional por las molestias (porcentaje o monto fijo sobre el importe actual).
        BigDecimal montoDescuento = BigDecimal.ZERO;
        if (valorDescuento.signum() > 0) {
            BigDecimal base = r.getImporteTotal() == null ? BigDecimal.ZERO : r.getImporteTotal();
            montoDescuento = req.tipoDescuento() == TipoDescuento.PORCENTAJE
                ? base.multiply(valorDescuento).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                : valorDescuento.setScale(2, RoundingMode.HALF_UP);
            if (montoDescuento.compareTo(base) > 0) {
                throw HotelSoporte.error("El descuento (S/ " + montoDescuento + ") no puede ser mayor al importe de la reserva (S/ " + base + ").");
            }
            r.setImporteTotal(base.subtract(montoDescuento));
            BigDecimal previo = r.getDescuentoAplicado() == null ? BigDecimal.ZERO : r.getDescuentoAplicado();
            r.setDescuentoAplicado(previo.add(montoDescuento));
        }

        ReporteIncidencia incidencia = req.incidenciaId() == null
            ? null
            : incidenciaService.resolverPorCambioDeHabitacion(staffLogin, req.incidenciaId(), r);

        // Nota visible en la reserva: qué se cambió, por qué y quién lo hizo.
        StringBuilder nota = new StringBuilder();
        nota.append(java.time.LocalDateTime.ofInstant(ahora, HotelSoporte.ZONA).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM HH:mm")));
        nota.append(" · Cambio de habitación ").append(anterior == null ? "—" : anterior.getNumero()).append(" → ").append(nueva.getNumero());
        if (incidencia != null) {
            nota.append(" por incidencia #").append(incidencia.getId());
        }
        if (montoDescuento.signum() > 0) {
            nota.append(" · Descuento ");
            if (req.tipoDescuento() == TipoDescuento.PORCENTAJE) {
                nota.append(valorDescuento.stripTrailingZeros().toPlainString()).append("% ");
            }
            nota.append("(S/ ").append(montoDescuento).append(")");
            if (estado != EstadoReserva.PENDIENTE_PAGO) {
                nota.append(" · Ya pagó: devolver S/ ").append(montoDescuento).append(" al cliente ").append(devolucion(r));
            }
        }
        if (req.motivo() != null && !req.motivo().isBlank()) {
            nota.append(" · Motivo: ").append(req.motivo().trim());
        }
        nota.append(" · Por: ").append(staffLogin);
        String historial = r.getObservacion() == null || r.getObservacion().isBlank() ? nota.toString() : r.getObservacion() + " | " + nota;
        r.setObservacion(historial.length() > 500 ? historial.substring(historial.length() - 500) : historial);

        r.setUsuarioModificacion(staffLogin);
        r.setFechaModificacion(ahora);
        return mapper.resumen(r);
    }

    // ------------------------------------------------------------------
    // 8, 9 y 10. Pago → CONFIRMADA → comprobante PDF + QR → correo
    // ------------------------------------------------------------------

    public ReservaResumen pagar(String login, Long reservaId, PagoRequest req) {
        return registrarPago(reservaDelCliente(login, reservaId), req, login, false);
    }

    /** Pago recibido por el administrador o el recepcionista en mostrador. */
    public ReservaResumen pagarComoAdmin(String staffLogin, Long reservaId, PagoRequest req) {
        return registrarPago(reservaPorId(reservaId), req, staffLogin, true);
    }

    private ReservaResumen registrarPago(Reserva r, PagoRequest req, String login, boolean personal) {
        // Reserva ya pagada: se cobra solo el saldo (noches agregadas). Lo puede pagar el cliente
        // desde "Mis reservas" (solo sus reservas) o el personal en recepción.
        if (r.getEstado() == EstadoReserva.CONFIRMADA || r.getEstado() == EstadoReserva.ACTIVA) {
            return cobrarSaldo(r, req, login);
        }
        if (r.getEstado() != EstadoReserva.PENDIENTE_PAGO) {
            throw HotelSoporte.error("Solo se pueden pagar reservas en estado PENDIENTE PAGO.");
        }
        String numeroOperacion = HotelSoporte.validarNumeroOperacion(req.metodoPago(), req.numeroOperacion());
        // La habitación pudo haber sido tomada por otra reserva mientras tanto: se vuelve a validar.
        long cruces = reservaRepository.contarCrucesExcepto(
            r.getHabitacion().getId(),
            r.getId(),
            r.getFechaEntrada(),
            r.getFechaSalida(),
            Set.of(EstadoReserva.CONFIRMADA, EstadoReserva.ACTIVA)
        );
        if (cruces > 0) {
            throw HotelSoporte.error("La habitación ya fue confirmada por otro cliente para esas fechas. Cancela y elige otra.");
        }
        Instant ahora = Instant.now();

        Pago pago = new Pago();
        pago.setCodigoPago(siguienteCodigoPago());
        pago.setMonto(r.getImporteTotal());
        pago.setMetodoPago(req.metodoPago());
        pago.setEstadoPago(EstadoPago.EXITOSO);
        pago.setNumeroOperacion(numeroOperacion);
        pago.setFechaPago(ahora);
        pago.setReserva(r);
        pago.setUsuarioCreacion(login);
        pago.setFechaCreacion(ahora);
        pagoRepository.save(pago);

        r.setEstado(EstadoReserva.CONFIRMADA);
        r.setUsuarioModificacion(login);
        r.setFechaModificacion(ahora);

        Comprobante comprobante = new Comprobante();
        comprobante.setCodigoComprobante(siguienteCodigoComprobante());
        comprobante.setContenidoQr(r.getCodigoReserva());
        comprobante.setPdfUrl("/api/cliente/reservas/" + r.getId() + "/comprobante");
        comprobante.setFechaEmision(ahora);
        comprobante.setReserva(r);
        comprobante.setUsuarioCreacion(login);
        comprobante.setFechaCreacion(ahora);
        comprobanteRepository.save(comprobante);

        DatosComprobante datos = datosComprobante(r, comprobante, pago);
        byte[] pdf = generator.generarPdf(datos);
        byte[] qr = generator.generarQrPng(r.getCodigoReserva(), 400);
        correoService.enviarConfirmacion(r.getUsuario().getCorreo(), r.getUsuario().getNombres(), r.getCodigoReserva(), pdf, qr);

        return mapper.resumen(r);
    }

    /**
     * Cobro del saldo de una reserva ya pagada (ej. el personal agregó noches con "Editar").
     * Lo puede pagar el propio cliente o el personal.
     * Registra un pago adicional solo por la diferencia; la reserva mantiene su estado.
     */
    private ReservaResumen cobrarSaldo(Reserva r, PagoRequest req, String login) {
        BigDecimal pagado = pagoRepository.sumarPorReserva(r.getId(), EstadoPago.EXITOSO);
        BigDecimal saldo = r.getImporteTotal().subtract(pagado);
        if (saldo.signum() <= 0) {
            throw HotelSoporte.error("La reserva " + r.getCodigoReserva() + " no tiene saldo pendiente por cobrar.");
        }
        String numeroOperacion = HotelSoporte.validarNumeroOperacion(req.metodoPago(), req.numeroOperacion());
        Instant ahora = Instant.now();

        Pago pago = new Pago();
        pago.setCodigoPago(siguienteCodigoPago());
        pago.setMonto(saldo);
        pago.setMetodoPago(req.metodoPago());
        pago.setEstadoPago(EstadoPago.EXITOSO);
        pago.setNumeroOperacion(numeroOperacion);
        pago.setFechaPago(ahora);
        pago.setReserva(r);
        pago.setUsuarioCreacion(login);
        pago.setFechaCreacion(ahora);
        pagoRepository.save(pago);

        HotelSoporte.agregarObservacion(
            r,
            ahora,
            "Cobro de saldo S/ " + saldo + " (" + req.metodoPago().name() + " " + numeroOperacion + ") · Total pagado S/ " +
            pagado.add(saldo) + " · Por: " + login
        );
        r.setUsuarioModificacion(login);
        r.setFechaModificacion(ahora);
        return mapper.resumen(r);
    }

    private String devolucion(Reserva r) {
        return HotelSoporte.devolucion(pagoRepository.findUltimoExitoso(r.getId()).map(Pago::getMetodoPago).orElse(null));
    }

    public ReservaResumen cancelar(String login, Long reservaId) {
        return cancelarReserva(reservaDelCliente(login, reservaId), login);
    }

    public ReservaResumen cancelarComoAdmin(String staffLogin, Long reservaId) {
        return cancelarReserva(reservaPorId(reservaId), staffLogin);
    }

    private ReservaResumen cancelarReserva(Reserva r, String login) {
        if (r.getEstado() != EstadoReserva.PENDIENTE_PAGO && r.getEstado() != EstadoReserva.CONFIRMADA) {
            throw HotelSoporte.error("Esta reserva ya no se puede cancelar.");
        }
        if (!r.getFechaEntrada().isAfter(HotelSoporte.hoy())) {
            throw HotelSoporte.error("Solo se puede cancelar hasta un día antes de la fecha de ingreso.");
        }
        r.setEstado(EstadoReserva.CANCELADA);
        r.setUsuarioModificacion(login);
        r.setFechaModificacion(Instant.now());
        return mapper.resumen(r);
    }

    @Transactional(readOnly = true)
    public byte[] comprobantePdf(String login, Long reservaId) {
        return comprobantePdf(reservaDelCliente(login, reservaId));
    }

    @Transactional(readOnly = true)
    public byte[] qrPng(String login, Long reservaId) {
        Reserva r = reservaDelCliente(login, reservaId);
        validarPagada(r);
        return generator.generarQrPng(r.getCodigoReserva(), 400);
    }

    /** También lo usan recepción y administración. */
    @Transactional(readOnly = true)
    public byte[] comprobantePdf(Reserva r) {
        validarPagada(r);
        Pago pago = pagoRepository.findUltimoExitoso(r.getId()).orElse(null);
        Comprobante comprobante = comprobanteRepository.findFirstByReservaId(r.getId()).orElse(null);
        return generator.generarPdf(datosComprobante(r, comprobante, pago));
    }

    // ------------------------------------------------------------------
    // Apoyo
    // ------------------------------------------------------------------

    private DatosComprobante datosComprobante(Reserva r, Comprobante comprobante, Pago pago) {
        DocumentoPersona doc = r.getUsuario() == null ? null : documentoRepository.findFirstByUsuarioIdOrderByIdAsc(r.getUsuario().getId()).orElse(null);
        return new DatosComprobante(
            comprobante == null ? "—" : comprobante.getCodigoComprobante(),
            r.getCodigoReserva(),
            HotelSoporte.nombreCompleto(r.getUsuario()),
            doc == null ? "—" : HotelSoporte.nombreDocumento(doc.getTipoDocumento()) + " " + doc.getNumeroDocumento(),
            r.getUsuario() == null ? "—" : r.getUsuario().getCorreo(),
            HotelSoporte.descripcionHabitacion(r.getHabitacion()),
            r.getFechaEntrada(),
            r.getHoraEntrada(),
            r.getFechaSalida(),
            r.getHoraSalida(),
            r.getCantidadNoches(),
            r.getCantidadHuespedes(),
            r.getDescuentoAplicado(),
            pago == null ? r.getImporteTotal() : pagoRepository.sumarPorReserva(r.getId(), EstadoPago.EXITOSO),
            pago == null ? "—" : pago.getMetodoPago().name(),
            pago == null ? null : pago.getNumeroOperacion(),
            r.getEstado().name(),
            comprobante == null ? Instant.now() : comprobante.getFechaEmision()
        );
    }

    private static void validarPagada(Reserva r) {
        if (r.getEstado() == EstadoReserva.PENDIENTE_PAGO || r.getEstado() == EstadoReserva.CANCELADA) {
            throw HotelSoporte.error("La reserva aún no tiene un pago confirmado, no hay comprobante.");
        }
    }

    /**
     * Editar fechas, horas y huéspedes de una reserva (administrador y recepcionista).
     * El importe se recalcula con la misma tarifa por noche que se acordó (los descuentos anteriores
     * se mantienen en la misma proporción). Si ya pagó, se anota cuánto falta cobrar o cuánto devolver.
     */
    public ReservaResumen editarReserva(String staffLogin, Long reservaId, EditarReservaRequest req) {
        Reserva r = reservaPorId(reservaId);
        EstadoReserva estado = r.getEstado();
        if (estado != EstadoReserva.PENDIENTE_PAGO && estado != EstadoReserva.CONFIRMADA && estado != EstadoReserva.ACTIVA) {
            throw HotelSoporte.error("Solo se pueden editar reservas pendientes de pago, confirmadas o activas.");
        }
        boolean activa = estado == EstadoReserva.ACTIVA;
        LocalDate entrada = activa || req.fechaEntrada() == null ? r.getFechaEntrada() : req.fechaEntrada();
        if (activa && req.fechaEntrada() != null && !req.fechaEntrada().equals(r.getFechaEntrada())) {
            throw HotelSoporte.error("El huésped ya ingresó: no se puede cambiar la fecha de entrada.");
        }
        LocalDate salida = req.fechaSalida();
        int noches;
        if (activa) {
            if (!salida.isAfter(entrada)) {
                throw HotelSoporte.error("La fecha de salida debe ser posterior a la fecha de entrada.");
            }
            if (salida.isBefore(HotelSoporte.hoy())) {
                throw HotelSoporte.error("La fecha de salida no puede ser anterior a hoy.");
            }
            noches = (int) ChronoUnit.DAYS.between(entrada, salida);
            if (noches > MAX_NOCHES) {
                throw HotelSoporte.error("La estadía máxima por reserva es de " + MAX_NOCHES + " noches.");
            }
        } else {
            noches = validarFechas(entrada, salida, req.cantidadHuespedes());
        }
        String[] horas = HotelSoporte.validarHoras(req.horaEntrada(), req.horaSalida());
        int huespedes = req.cantidadHuespedes();

        Habitacion h = r.getHabitacion();
        if (h != null && h.getCapacidad() != null && h.getCapacidad() < huespedes) {
            throw HotelSoporte.error(
                "La habitación " + h.getNumero() + " es para " + h.getCapacidad() + " persona(s). Primero cámbiala con el botón \"Habitación\"."
            );
        }
        if (h != null && reservaRepository.contarCrucesExcepto(h.getId(), r.getId(), entrada, salida, HotelSoporte.ESTADOS_QUE_OCUPAN) > 0) {
            throw HotelSoporte.error(
                "La habitación " + h.getNumero() + " ya está reservada en parte de esas fechas. Elige otras fechas o cambia de habitación."
            );
        }

        boolean sinCambios =
            entrada.equals(r.getFechaEntrada()) &&
            salida.equals(r.getFechaSalida()) &&
            horas[0].equals(r.getHoraEntrada()) &&
            horas[1].equals(r.getHoraSalida()) &&
            Integer.valueOf(huespedes).equals(r.getCantidadHuespedes());
        if (sinCambios) {
            throw HotelSoporte.error("No hay cambios que guardar.");
        }

        // Misma tarifa por noche acordada: importe y descuentos en proporción a las nuevas noches.
        int nochesAntes = r.getCantidadNoches() == null || r.getCantidadNoches() < 1 ? 1 : r.getCantidadNoches();
        BigDecimal importeAntes = r.getImporteTotal() == null ? BigDecimal.ZERO : r.getImporteTotal();
        BigDecimal descuentoAntes = r.getDescuentoAplicado() == null ? BigDecimal.ZERO : r.getDescuentoAplicado();
        BigDecimal brutoNuevo = importeAntes.add(descuentoAntes).multiply(BigDecimal.valueOf(noches)).divide(BigDecimal.valueOf(nochesAntes), 2, RoundingMode.HALF_UP);
        BigDecimal descuentoNuevo = descuentoAntes.multiply(BigDecimal.valueOf(noches)).divide(BigDecimal.valueOf(nochesAntes), 2, RoundingMode.HALF_UP);
        BigDecimal importeNuevo = brutoNuevo.subtract(descuentoNuevo);

        StringBuilder nota = new StringBuilder("Reserva editada: ");
        nota.append(HotelSoporte.FECHA.format(r.getFechaEntrada())).append(" ").append(r.getHoraEntrada()).append(" → ")
            .append(HotelSoporte.FECHA.format(r.getFechaSalida())).append(" ").append(r.getHoraSalida())
            .append(" (").append(nochesAntes).append(" noche(s), ").append(r.getCantidadHuespedes()).append(" huésped(es))");
        nota.append(" pasa a ").append(HotelSoporte.FECHA.format(entrada)).append(" ").append(horas[0]).append(" → ")
            .append(HotelSoporte.FECHA.format(salida)).append(" ").append(horas[1])
            .append(" (").append(noches).append(" noche(s), ").append(huespedes).append(" huésped(es))");
        nota.append(" · Importe S/ ").append(importeAntes).append(" → S/ ").append(importeNuevo);
        if (estado != EstadoReserva.PENDIENTE_PAGO) {
            BigDecimal pagado = pagoRepository
                .findPorReservaYEstado(r.getId(), EstadoPago.EXITOSO)
                .stream()
                .map(Pago::getMonto)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal saldo = pagado.subtract(importeNuevo);
            nota.append(" · Pagado S/ ").append(pagado);
            if (saldo.signum() < 0) {
                nota.append(" · Falta cobrar S/ ").append(saldo.negate());
            } else if (saldo.signum() > 0) {
                nota.append(" · Devolver S/ ").append(saldo).append(" al cliente ").append(devolucion(r));
            }
        }
        if (req.motivo() != null && !req.motivo().isBlank()) {
            nota.append(" · Motivo: ").append(req.motivo().trim());
        }
        nota.append(" · Por: ").append(staffLogin);

        if (!entrada.equals(r.getFechaEntrada())) {
            // Cambió el día de llegada: los recordatorios se vuelven a enviar.
            r.setRecordatorio2DiasEnviado(false);
            r.setRecordatorio1DiaEnviado(false);
        }
        r.setFechaEntrada(entrada);
        r.setHoraEntrada(horas[0]);
        r.setFechaSalida(salida);
        r.setHoraSalida(horas[1]);
        r.setCantidadHuespedes(huespedes);
        r.setCantidadNoches(noches);
        r.setImporteTotal(importeNuevo);
        r.setDescuentoAplicado(descuentoNuevo);
        Instant ahora = Instant.now();
        HotelSoporte.agregarObservacion(r, ahora, nota.toString());
        r.setUsuarioModificacion(staffLogin);
        r.setFechaModificacion(ahora);
        return mapper.resumen(r);
    }

    private Reserva reservaPorId(Long reservaId) {
        return reservaRepository.findConDetalle(reservaId).orElseThrow(() -> HotelSoporte.noEncontrado("La reserva no existe."));
    }

    private Reserva reservaDelCliente(String login, Long reservaId) {
        Reserva r = reservaPorId(reservaId);
        if (r.getUsuario() == null || r.getUsuario().getUser() == null || !login.equals(r.getUsuario().getUser().getLogin())) {
            throw HotelSoporte.prohibido("Esta reserva no te pertenece.");
        }
        return r;
    }

    private Usuario clienteActivo(String login) {
        Usuario usuario = usuarioRepository
            .findPorLogin(login)
            .orElseThrow(() -> HotelSoporte.error("Tu cuenta no tiene un perfil de cliente. Regístrate como cliente."));
        if (usuario.getEstado() != EstadoUsuario.ACTIVO) {
            throw HotelSoporte.error("Tu cuenta no está activa.");
        }
        return usuario;
    }

    private int validarFechas(LocalDate entrada, LocalDate salida, Integer huespedes) {
        if (entrada == null || salida == null) {
            throw HotelSoporte.error("Ingresa la fecha de entrada y la fecha de salida.");
        }
        if (entrada.isBefore(HotelSoporte.hoy())) {
            throw HotelSoporte.error("La fecha de entrada no puede ser anterior a hoy (" + HotelSoporte.FECHA.format(HotelSoporte.hoy()) + ").");
        }
        if (!salida.isAfter(entrada)) {
            throw HotelSoporte.error("La fecha de salida debe ser posterior a la fecha de entrada.");
        }
        long noches = ChronoUnit.DAYS.between(entrada, salida);
        if (noches > MAX_NOCHES) {
            throw HotelSoporte.error("La estadía máxima por reserva es de " + MAX_NOCHES + " noches.");
        }
        if (huespedes == null || huespedes < 1 || huespedes > 10) {
            throw HotelSoporte.error("La cantidad de huéspedes debe estar entre 1 y 10.");
        }
        return (int) noches;
    }

    private void validarHabitacion(Habitacion h, CotizarRequest req) {
        if (h.getCapacidad() < req.cantidadHuespedes()) {
            throw HotelSoporte.error("La habitación " + h.getNumero() + " tiene capacidad para " + h.getCapacidad() + " persona(s).");
        }
        if (h.getEstado() == EstadoHabitacion.MANTENIMIENTO) {
            throw HotelSoporte.error("La habitación " + h.getNumero() + " está en mantenimiento.");
        }
        long cruces = reservaRepository.contarCruces(h.getId(), req.fechaEntrada(), req.fechaSalida(), HotelSoporte.ESTADOS_QUE_OCUPAN);
        if (cruces > 0) {
            throw HotelSoporte.error("La habitación " + h.getNumero() + " ya no está disponible en esas fechas.");
        }
    }

    private Promocion buscarPromocion(String codigo, LocalDate entrada, int noches, int huespedes) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        Promocion p = promocionRepository
            .findAll()
            .stream()
            .filter(x -> x.getCodigoPromocion() != null && x.getCodigoPromocion().equalsIgnoreCase(codigo.trim()))
            .findFirst()
            .orElseThrow(() -> HotelSoporte.error("El código de promoción " + codigo.trim() + " no existe."));
        String motivo = motivoNoAplica(p, entrada, noches, huespedes);
        if (motivo != null) {
            throw HotelSoporte.error("La promoción " + p.getCodigoPromocion() + " no aplica: " + motivo);
        }
        return p;
    }

    /** null si la promoción aplica; si no, el motivo en palabras para el cliente. */
    private static String motivoNoAplica(Promocion p, LocalDate entrada, int noches, int huespedes) {
        if (!Boolean.TRUE.equals(p.getActivo())) {
            return "no está activa.";
        }
        if (entrada.isBefore(p.getFechaInicio()) || entrada.isAfter(p.getFechaFin())) {
            return "es válida para ingresos del " + HotelSoporte.FECHA.format(p.getFechaInicio()) + " al " + HotelSoporte.FECHA.format(p.getFechaFin()) + ".";
        }
        if (p.getMinNoches() != null && noches < p.getMinNoches()) {
            return "requiere mínimo " + p.getMinNoches() + " noches.";
        }
        if (p.getMinHuespedes() != null && huespedes < p.getMinHuespedes()) {
            return "requiere mínimo " + p.getMinHuespedes() + " huéspedes.";
        }
        return null;
    }

    private static BigDecimal calcularDescuento(Promocion p, BigDecimal subtotal) {
        if (p == null) {
            return BigDecimal.ZERO.setScale(2);
        }
        BigDecimal descuento = p.getTipoDescuento() == TipoDescuento.PORCENTAJE
            ? subtotal.multiply(p.getValorDescuento()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
            : p.getValorDescuento();
        return descuento.min(subtotal).setScale(2, RoundingMode.HALF_UP);
    }

    /** RES-20261120-0001: prefijo + fecha de hoy + correlativo del día. */
    private String siguienteCodigo(String prefijo) {
        String base = prefijo + "-" + HotelSoporte.FECHA_CODIGO.format(HotelSoporte.hoy()) + "-";
        long n = reservaRepository.countByCodigoReservaStartingWith(base) + 1;
        return base + String.format("%04d", n);
    }

    private String siguienteCodigoPago() {
        String base = "PAG-" + HotelSoporte.FECHA_CODIGO.format(HotelSoporte.hoy()) + "-";
        return base + String.format("%04d", pagoRepository.countByCodigoPagoStartingWith(base) + 1);
    }

    private String siguienteCodigoComprobante() {
        String base = "CMP-" + HotelSoporte.FECHA_CODIGO.format(HotelSoporte.hoy()) + "-";
        return base + String.format("%04d", comprobanteRepository.countByCodigoComprobanteStartingWith(base) + 1);
    }
}
