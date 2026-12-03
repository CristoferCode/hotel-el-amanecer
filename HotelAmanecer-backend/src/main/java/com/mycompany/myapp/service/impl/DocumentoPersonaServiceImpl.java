package com.mycompany.myapp.service.impl;

import com.mycompany.myapp.domain.DocumentoPersona;
import com.mycompany.myapp.repository.DocumentoPersonaRepository;
import com.mycompany.myapp.service.DocumentoPersonaService;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.DocumentoPersona}.
 */
@Service
@Transactional
public class DocumentoPersonaServiceImpl implements DocumentoPersonaService {

    private static final Logger LOG = LoggerFactory.getLogger(DocumentoPersonaServiceImpl.class);

    private final DocumentoPersonaRepository documentoPersonaRepository;

    public DocumentoPersonaServiceImpl(DocumentoPersonaRepository documentoPersonaRepository) {
        this.documentoPersonaRepository = documentoPersonaRepository;
    }

    @Override
    public DocumentoPersona save(DocumentoPersona documentoPersona) {
        LOG.debug("Request to save DocumentoPersona : {}", documentoPersona);
        return documentoPersonaRepository.save(documentoPersona);
    }

    @Override
    public DocumentoPersona update(DocumentoPersona documentoPersona) {
        LOG.debug("Request to update DocumentoPersona : {}", documentoPersona);
        return documentoPersonaRepository.save(documentoPersona);
    }

    @Override
    public Optional<DocumentoPersona> partialUpdate(DocumentoPersona documentoPersona) {
        LOG.debug("Request to partially update DocumentoPersona : {}", documentoPersona);

        return documentoPersonaRepository
            .findById(documentoPersona.getId())
            .map(existingDocumentoPersona -> {
                updateIfPresent(existingDocumentoPersona::setTipoDocumento, documentoPersona.getTipoDocumento());
                updateIfPresent(existingDocumentoPersona::setNumeroDocumento, documentoPersona.getNumeroDocumento());
                updateIfPresent(existingDocumentoPersona::setFechaVencimiento, documentoPersona.getFechaVencimiento());
                updateIfPresent(existingDocumentoPersona::setUsuarioCreacion, documentoPersona.getUsuarioCreacion());
                updateIfPresent(existingDocumentoPersona::setFechaCreacion, documentoPersona.getFechaCreacion());
                updateIfPresent(existingDocumentoPersona::setUsuarioModificacion, documentoPersona.getUsuarioModificacion());
                updateIfPresent(existingDocumentoPersona::setFechaModificacion, documentoPersona.getFechaModificacion());

                return existingDocumentoPersona;
            })
            .map(documentoPersonaRepository::save);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentoPersona> findAll() {
        LOG.debug("Request to get all DocumentoPersonas");
        return documentoPersonaRepository.findAll();
    }

    public List<DocumentoPersona> findAllWithEagerRelationships() {
        return documentoPersonaRepository.findAllWithEagerRelationships();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DocumentoPersona> findOne(Long id) {
        LOG.debug("Request to get DocumentoPersona : {}", id);
        return documentoPersonaRepository.findOneWithEagerRelationships(id);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete DocumentoPersona : {}", id);
        documentoPersonaRepository.deleteById(id);
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
