package com.mycompany.myapp.service.impl;

import com.mycompany.myapp.domain.TelefonoPersona;
import com.mycompany.myapp.repository.TelefonoPersonaRepository;
import com.mycompany.myapp.service.TelefonoPersonaService;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.TelefonoPersona}.
 */
@Service
@Transactional
public class TelefonoPersonaServiceImpl implements TelefonoPersonaService {

    private static final Logger LOG = LoggerFactory.getLogger(TelefonoPersonaServiceImpl.class);

    private final TelefonoPersonaRepository telefonoPersonaRepository;

    public TelefonoPersonaServiceImpl(TelefonoPersonaRepository telefonoPersonaRepository) {
        this.telefonoPersonaRepository = telefonoPersonaRepository;
    }

    @Override
    public TelefonoPersona save(TelefonoPersona telefonoPersona) {
        LOG.debug("Request to save TelefonoPersona : {}", telefonoPersona);
        return telefonoPersonaRepository.save(telefonoPersona);
    }

    @Override
    public TelefonoPersona update(TelefonoPersona telefonoPersona) {
        LOG.debug("Request to update TelefonoPersona : {}", telefonoPersona);
        return telefonoPersonaRepository.save(telefonoPersona);
    }

    @Override
    public Optional<TelefonoPersona> partialUpdate(TelefonoPersona telefonoPersona) {
        LOG.debug("Request to partially update TelefonoPersona : {}", telefonoPersona);

        return telefonoPersonaRepository
            .findById(telefonoPersona.getId())
            .map(existingTelefonoPersona -> {
                updateIfPresent(existingTelefonoPersona::setCodigoPais, telefonoPersona.getCodigoPais());
                updateIfPresent(existingTelefonoPersona::setNumeroTelefono, telefonoPersona.getNumeroTelefono());
                updateIfPresent(existingTelefonoPersona::setUsuarioCreacion, telefonoPersona.getUsuarioCreacion());
                updateIfPresent(existingTelefonoPersona::setFechaCreacion, telefonoPersona.getFechaCreacion());
                updateIfPresent(existingTelefonoPersona::setUsuarioModificacion, telefonoPersona.getUsuarioModificacion());
                updateIfPresent(existingTelefonoPersona::setFechaModificacion, telefonoPersona.getFechaModificacion());

                return existingTelefonoPersona;
            })
            .map(telefonoPersonaRepository::save);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TelefonoPersona> findAll() {
        LOG.debug("Request to get all TelefonoPersonas");
        return telefonoPersonaRepository.findAll();
    }

    public List<TelefonoPersona> findAllWithEagerRelationships() {
        return telefonoPersonaRepository.findAllWithEagerRelationships();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TelefonoPersona> findOne(Long id) {
        LOG.debug("Request to get TelefonoPersona : {}", id);
        return telefonoPersonaRepository.findOneWithEagerRelationships(id);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete TelefonoPersona : {}", id);
        telefonoPersonaRepository.deleteById(id);
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
