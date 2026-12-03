package com.mycompany.myapp.service.impl;

import com.mycompany.myapp.domain.UsuarioTemporal;
import com.mycompany.myapp.repository.UsuarioTemporalRepository;
import com.mycompany.myapp.service.UsuarioTemporalService;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.UsuarioTemporal}.
 */
@Service
@Transactional
public class UsuarioTemporalServiceImpl implements UsuarioTemporalService {

    private static final Logger LOG = LoggerFactory.getLogger(UsuarioTemporalServiceImpl.class);

    private final UsuarioTemporalRepository usuarioTemporalRepository;

    public UsuarioTemporalServiceImpl(UsuarioTemporalRepository usuarioTemporalRepository) {
        this.usuarioTemporalRepository = usuarioTemporalRepository;
    }

    @Override
    public UsuarioTemporal save(UsuarioTemporal usuarioTemporal) {
        LOG.debug("Request to save UsuarioTemporal : {}", usuarioTemporal);
        return usuarioTemporalRepository.save(usuarioTemporal);
    }

    @Override
    public UsuarioTemporal update(UsuarioTemporal usuarioTemporal) {
        LOG.debug("Request to update UsuarioTemporal : {}", usuarioTemporal);
        return usuarioTemporalRepository.save(usuarioTemporal);
    }

    @Override
    public Optional<UsuarioTemporal> partialUpdate(UsuarioTemporal usuarioTemporal) {
        LOG.debug("Request to partially update UsuarioTemporal : {}", usuarioTemporal);

        return usuarioTemporalRepository
            .findById(usuarioTemporal.getId())
            .map(existingUsuarioTemporal -> {
                updateIfPresent(existingUsuarioTemporal::setNombres, usuarioTemporal.getNombres());
                updateIfPresent(existingUsuarioTemporal::setApellidos, usuarioTemporal.getApellidos());
                updateIfPresent(existingUsuarioTemporal::setCorreo, usuarioTemporal.getCorreo());
                updateIfPresent(existingUsuarioTemporal::setEstadoVerificacion, usuarioTemporal.getEstadoVerificacion());
                updateIfPresent(existingUsuarioTemporal::setUsuarioCreacion, usuarioTemporal.getUsuarioCreacion());
                updateIfPresent(existingUsuarioTemporal::setFechaCreacion, usuarioTemporal.getFechaCreacion());
                updateIfPresent(existingUsuarioTemporal::setUsuarioModificacion, usuarioTemporal.getUsuarioModificacion());
                updateIfPresent(existingUsuarioTemporal::setFechaModificacion, usuarioTemporal.getFechaModificacion());

                return existingUsuarioTemporal;
            })
            .map(usuarioTemporalRepository::save);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioTemporal> findAll() {
        LOG.debug("Request to get all UsuarioTemporals");
        return usuarioTemporalRepository.findAll();
    }

    public List<UsuarioTemporal> findAllWithEagerRelationships() {
        return usuarioTemporalRepository.findAllWithEagerRelationships();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UsuarioTemporal> findOne(Long id) {
        LOG.debug("Request to get UsuarioTemporal : {}", id);
        return usuarioTemporalRepository.findOneWithEagerRelationships(id);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete UsuarioTemporal : {}", id);
        usuarioTemporalRepository.deleteById(id);
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
