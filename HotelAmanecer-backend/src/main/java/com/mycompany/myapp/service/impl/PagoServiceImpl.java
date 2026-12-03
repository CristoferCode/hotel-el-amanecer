package com.mycompany.myapp.service.impl;

import com.mycompany.myapp.domain.Pago;
import com.mycompany.myapp.repository.PagoRepository;
import com.mycompany.myapp.service.PagoService;
import java.util.Optional;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.Pago}.
 */
@Service
@Transactional
public class PagoServiceImpl implements PagoService {

    private static final Logger LOG = LoggerFactory.getLogger(PagoServiceImpl.class);

    private final PagoRepository pagoRepository;

    public PagoServiceImpl(PagoRepository pagoRepository) {
        this.pagoRepository = pagoRepository;
    }

    @Override
    public Pago save(Pago pago) {
        LOG.debug("Request to save Pago : {}", pago);
        return pagoRepository.save(pago);
    }

    @Override
    public Pago update(Pago pago) {
        LOG.debug("Request to update Pago : {}", pago);
        return pagoRepository.save(pago);
    }

    @Override
    public Optional<Pago> partialUpdate(Pago pago) {
        LOG.debug("Request to partially update Pago : {}", pago);

        return pagoRepository
            .findById(pago.getId())
            .map(existingPago -> {
                updateIfPresent(existingPago::setCodigoPago, pago.getCodigoPago());
                updateIfPresent(existingPago::setMonto, pago.getMonto());
                updateIfPresent(existingPago::setMetodoPago, pago.getMetodoPago());
                updateIfPresent(existingPago::setEstadoPago, pago.getEstadoPago());
                updateIfPresent(existingPago::setNumeroOperacion, pago.getNumeroOperacion());
                updateIfPresent(existingPago::setFechaPago, pago.getFechaPago());
                updateIfPresent(existingPago::setUsuarioCreacion, pago.getUsuarioCreacion());
                updateIfPresent(existingPago::setFechaCreacion, pago.getFechaCreacion());
                updateIfPresent(existingPago::setUsuarioModificacion, pago.getUsuarioModificacion());
                updateIfPresent(existingPago::setFechaModificacion, pago.getFechaModificacion());

                return existingPago;
            })
            .map(pagoRepository::save);
    }

    public Page<Pago> findAllWithEagerRelationships(Pageable pageable) {
        return pagoRepository.findAllWithEagerRelationships(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Pago> findOne(Long id) {
        LOG.debug("Request to get Pago : {}", id);
        return pagoRepository.findOneWithEagerRelationships(id);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Pago : {}", id);
        pagoRepository.deleteById(id);
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
