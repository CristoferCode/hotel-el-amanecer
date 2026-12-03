package com.mycompany.myapp.service.hotel;

import com.mycompany.myapp.domain.DocumentoPersona;
import com.mycompany.myapp.domain.Reserva;
import com.mycompany.myapp.domain.TelefonoPersona;
import com.mycompany.myapp.domain.Usuario;
import com.mycompany.myapp.domain.enumeration.EstadoPago;
import com.mycompany.myapp.repository.hotel.ComprobanteHotelRepository;
import com.mycompany.myapp.repository.hotel.DocumentoHotelRepository;
import com.mycompany.myapp.repository.hotel.PagoHotelRepository;
import com.mycompany.myapp.repository.hotel.TelefonoHotelRepository;
import com.mycompany.myapp.service.hotel.dto.HotelDto.ReservaResumen;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/** Arma el ReservaResumen con los datos del cliente (documento y celular) y si tiene comprobante. */
@Component
public class ReservaMapper {

    private final DocumentoHotelRepository documentoRepository;
    private final TelefonoHotelRepository telefonoRepository;
    private final ComprobanteHotelRepository comprobanteRepository;
    private final PagoHotelRepository pagoRepository;

    public ReservaMapper(
        DocumentoHotelRepository documentoRepository,
        TelefonoHotelRepository telefonoRepository,
        ComprobanteHotelRepository comprobanteRepository,
        PagoHotelRepository pagoRepository
    ) {
        this.documentoRepository = documentoRepository;
        this.telefonoRepository = telefonoRepository;
        this.comprobanteRepository = comprobanteRepository;
        this.pagoRepository = pagoRepository;
    }

    private java.math.BigDecimal pagado(Reserva r) {
        return pagoRepository.sumarPorReserva(r.getId(), EstadoPago.EXITOSO);
    }

    private String medioPago(Reserva r) {
        return pagoRepository.findUltimoExitoso(r.getId()).map(p -> p.getMetodoPago() == null ? null : p.getMetodoPago().name()).orElse(null);
    }

    public ReservaResumen resumen(Reserva r) {
        Usuario u = r.getUsuario();
        DocumentoPersona doc = u == null ? null : documentoRepository.findFirstByUsuarioIdOrderByIdAsc(u.getId()).orElse(null);
        String celular = u == null
            ? null
            : telefonoRepository.findFirstByUsuarioIdOrderByIdAsc(u.getId()).map(TelefonoPersona::getNumeroTelefono).orElse(null);
        return HotelSoporte.resumen(r, doc, celular, comprobanteRepository.findFirstByReservaId(r.getId()).isPresent(), pagado(r), medioPago(r));
    }

    /** Versión por lotes para listados (evita una consulta por fila para documento y celular). */
    public List<ReservaResumen> resumenes(List<Reserva> reservas) {
        List<Long> ids = reservas.stream().map(Reserva::getUsuario).filter(Objects::nonNull).map(Usuario::getId).distinct().toList();
        Map<Long, DocumentoPersona> docs = ids.isEmpty()
            ? Map.of()
            : documentoRepository
                .findPorUsuarios(ids)
                .stream()
                .collect(Collectors.toMap(d -> d.getUsuario().getId(), Function.identity(), (a, b) -> a));
        Map<Long, String> celulares = ids.isEmpty()
            ? Map.of()
            : telefonoRepository
                .findPorUsuarios(ids)
                .stream()
                .collect(Collectors.toMap(t -> t.getUsuario().getId(), TelefonoPersona::getNumeroTelefono, (a, b) -> a));
        return reservas
            .stream()
            .map(r -> {
                Long uid = r.getUsuario() == null ? null : r.getUsuario().getId();
                return HotelSoporte.resumen(
                    r,
                    uid == null ? null : docs.get(uid),
                    uid == null ? null : celulares.get(uid),
                    comprobanteRepository.findFirstByReservaId(r.getId()).isPresent(),
                    pagado(r),
                    medioPago(r)
                );
            })
            .toList();
    }
}
