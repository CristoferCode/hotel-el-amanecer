package com.mycompany.myapp.service.impl;

import com.mycompany.myapp.domain.Promocion;
import com.mycompany.myapp.repository.PromocionRepository;
import com.mycompany.myapp.service.PromocionService;
import java.util.Optional;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.Promocion}.
 */
@Service
@Transactional
public class PromocionServiceImpl implements PromocionService {

    private static final Logger LOG = LoggerFactory.getLogger(PromocionServiceImpl.class);

    private final PromocionRepository promocionRepository;

    public PromocionServiceImpl(PromocionRepository promocionRepository) {
        this.promocionRepository = promocionRepository;
    }

    @Override
    public Promocion save(Promocion promocion) {
        LOG.debug("Request to save Promocion : {}", promocion);
        return promocionRepository.save(promocion);
    }

    @Override
    public Promocion update(Promocion promocion) {
        LOG.debug("Request to update Promocion : {}", promocion);
        return promocionRepository.save(promocion);
    }

    @Override
    public Optional<Promocion> partialUpdate(Promocion promocion) {
        LOG.debug("Request to partially update Promocion : {}", promocion);

        return promocionRepository
            .findById(promocion.getId())
            .map(existingPromocion -> {
                updateIfPresent(existingPromocion::setCodigoPromocion, promocion.getCodigoPromocion());
                updateIfPresent(existingPromocion::setDescripcion, promocion.getDescripcion());
                updateIfPresent(existingPromocion::setCategoria, promocion.getCategoria());
                updateIfPresent(existingPromocion::setTipoDescuento, promocion.getTipoDescuento());
                updateIfPresent(existingPromocion::setValorDescuento, promocion.getValorDescuento());
                updateIfPresent(existingPromocion::setMinNoches, promocion.getMinNoches());
                updateIfPresent(existingPromocion::setMinHuespedes, promocion.getMinHuespedes());
                updateIfPresent(existingPromocion::setFechaInicio, promocion.getFechaInicio());
                updateIfPresent(existingPromocion::setFechaFin, promocion.getFechaFin());
                updateIfPresent(existingPromocion::setActivo, promocion.getActivo());
                updateIfPresent(existingPromocion::setUsuarioCreacion, promocion.getUsuarioCreacion());
                updateIfPresent(existingPromocion::setFechaCreacion, promocion.getFechaCreacion());
                updateIfPresent(existingPromocion::setUsuarioModificacion, promocion.getUsuarioModificacion());
                updateIfPresent(existingPromocion::setFechaModificacion, promocion.getFechaModificacion());

                return existingPromocion;
            })
            .map(promocionRepository::save);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Promocion> findOne(Long id) {
        LOG.debug("Request to get Promocion : {}", id);
        return promocionRepository.findById(id);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Promocion : {}", id);
        promocionRepository.deleteById(id);
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
