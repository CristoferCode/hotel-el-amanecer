package com.mycompany.myapp.service.impl;

import com.mycompany.myapp.domain.CorreoValidacion;
import com.mycompany.myapp.repository.CorreoValidacionRepository;
import com.mycompany.myapp.service.CorreoValidacionService;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.CorreoValidacion}.
 */
@Service
@Transactional
public class CorreoValidacionServiceImpl implements CorreoValidacionService {

    private static final Logger LOG = LoggerFactory.getLogger(CorreoValidacionServiceImpl.class);

    private final CorreoValidacionRepository correoValidacionRepository;

    public CorreoValidacionServiceImpl(CorreoValidacionRepository correoValidacionRepository) {
        this.correoValidacionRepository = correoValidacionRepository;
    }

    @Override
    public CorreoValidacion save(CorreoValidacion correoValidacion) {
        LOG.debug("Request to save CorreoValidacion : {}", correoValidacion);
        return correoValidacionRepository.save(correoValidacion);
    }

    @Override
    public CorreoValidacion update(CorreoValidacion correoValidacion) {
        LOG.debug("Request to update CorreoValidacion : {}", correoValidacion);
        return correoValidacionRepository.save(correoValidacion);
    }

    @Override
    public Optional<CorreoValidacion> partialUpdate(CorreoValidacion correoValidacion) {
        LOG.debug("Request to partially update CorreoValidacion : {}", correoValidacion);

        return correoValidacionRepository
            .findById(correoValidacion.getId())
            .map(existingCorreoValidacion -> {
                updateIfPresent(existingCorreoValidacion::setCorreo, correoValidacion.getCorreo());
                updateIfPresent(existingCorreoValidacion::setCodigoVerificacion, correoValidacion.getCodigoVerificacion());
                updateIfPresent(existingCorreoValidacion::setFechaExpiracion, correoValidacion.getFechaExpiracion());
                updateIfPresent(existingCorreoValidacion::setIntentos, correoValidacion.getIntentos());
                updateIfPresent(existingCorreoValidacion::setUsuarioCreacion, correoValidacion.getUsuarioCreacion());
                updateIfPresent(existingCorreoValidacion::setFechaCreacion, correoValidacion.getFechaCreacion());
                updateIfPresent(existingCorreoValidacion::setUsuarioModificacion, correoValidacion.getUsuarioModificacion());
                updateIfPresent(existingCorreoValidacion::setFechaModificacion, correoValidacion.getFechaModificacion());

                return existingCorreoValidacion;
            })
            .map(correoValidacionRepository::save);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CorreoValidacion> findAll() {
        LOG.debug("Request to get all CorreoValidacions");
        return correoValidacionRepository.findAll();
    }

    /**
     *  Get all the correoValidacions where UsuarioTemporal is {@code null}.
     *  @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<CorreoValidacion> findAllWhereUsuarioTemporalIsNull() {
        LOG.debug("Request to get all correoValidacions where UsuarioTemporal is null");
        return StreamSupport.stream(correoValidacionRepository.findAll().spliterator(), false)
            .filter(correoValidacion -> correoValidacion.getUsuarioTemporal() == null)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CorreoValidacion> findOne(Long id) {
        LOG.debug("Request to get CorreoValidacion : {}", id);
        return correoValidacionRepository.findById(id);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete CorreoValidacion : {}", id);
        correoValidacionRepository.deleteById(id);
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
