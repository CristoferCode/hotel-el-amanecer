package com.mycompany.myapp.service.impl;

import com.mycompany.myapp.domain.Reserva;
import com.mycompany.myapp.repository.ReservaRepository;
import com.mycompany.myapp.service.ReservaService;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.Reserva}.
 */
@Service
@Transactional
public class ReservaServiceImpl implements ReservaService {

    private static final Logger LOG = LoggerFactory.getLogger(ReservaServiceImpl.class);

    private final ReservaRepository reservaRepository;

    public ReservaServiceImpl(ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    @Override
    public Reserva save(Reserva reserva) {
        LOG.debug("Request to save Reserva : {}", reserva);
        return reservaRepository.save(reserva);
    }

    @Override
    public Reserva update(Reserva reserva) {
        LOG.debug("Request to update Reserva : {}", reserva);
        return reservaRepository.save(reserva);
    }

    @Override
    public Optional<Reserva> partialUpdate(Reserva reserva) {
        LOG.debug("Request to partially update Reserva : {}", reserva);

        return reservaRepository
            .findById(reserva.getId())
            .map(existingReserva -> {
                updateIfPresent(existingReserva::setCodigoReserva, reserva.getCodigoReserva());
                updateIfPresent(existingReserva::setFechaEntrada, reserva.getFechaEntrada());
                updateIfPresent(existingReserva::setHoraEntrada, reserva.getHoraEntrada());
                updateIfPresent(existingReserva::setFechaSalida, reserva.getFechaSalida());
                updateIfPresent(existingReserva::setHoraSalida, reserva.getHoraSalida());
                updateIfPresent(existingReserva::setCantidadHuespedes, reserva.getCantidadHuespedes());
                updateIfPresent(existingReserva::setCantidadNoches, reserva.getCantidadNoches());
                updateIfPresent(existingReserva::setDescuentoAplicado, reserva.getDescuentoAplicado());
                updateIfPresent(existingReserva::setImporteTotal, reserva.getImporteTotal());
                updateIfPresent(existingReserva::setEstado, reserva.getEstado());
                updateIfPresent(existingReserva::setFechaHoraCheckIn, reserva.getFechaHoraCheckIn());
                updateIfPresent(existingReserva::setFechaHoraCheckOut, reserva.getFechaHoraCheckOut());
                updateIfPresent(existingReserva::setRecordatorio2DiasEnviado, reserva.getRecordatorio2DiasEnviado());
                updateIfPresent(existingReserva::setRecordatorio1DiaEnviado, reserva.getRecordatorio1DiaEnviado());
                updateIfPresent(existingReserva::setUsuarioCreacion, reserva.getUsuarioCreacion());
                updateIfPresent(existingReserva::setFechaCreacion, reserva.getFechaCreacion());
                updateIfPresent(existingReserva::setUsuarioModificacion, reserva.getUsuarioModificacion());
                updateIfPresent(existingReserva::setFechaModificacion, reserva.getFechaModificacion());

                return existingReserva;
            })
            .map(reservaRepository::save);
    }

    public Page<Reserva> findAllWithEagerRelationships(Pageable pageable) {
        return reservaRepository.findAllWithEagerRelationships(pageable);
    }

    /**
     *  Get all the reservas where Comprobante is {@code null}.
     *  @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<Reserva> findAllWhereComprobanteIsNull() {
        LOG.debug("Request to get all reservas where Comprobante is null");
        return StreamSupport.stream(reservaRepository.findAll().spliterator(), false)
            .filter(reserva -> reserva.getComprobante() == null)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Reserva> findOne(Long id) {
        LOG.debug("Request to get Reserva : {}", id);
        return reservaRepository.findOneWithEagerRelationships(id);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Reserva : {}", id);
        reservaRepository.deleteById(id);
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
