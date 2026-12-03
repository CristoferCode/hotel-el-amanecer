package com.mycompany.myapp.service.impl;

import com.mycompany.myapp.domain.Comprobante;
import com.mycompany.myapp.repository.ComprobanteRepository;
import com.mycompany.myapp.service.ComprobanteService;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.Comprobante}.
 */
@Service
@Transactional
public class ComprobanteServiceImpl implements ComprobanteService {

    private static final Logger LOG = LoggerFactory.getLogger(ComprobanteServiceImpl.class);

    private final ComprobanteRepository comprobanteRepository;

    public ComprobanteServiceImpl(ComprobanteRepository comprobanteRepository) {
        this.comprobanteRepository = comprobanteRepository;
    }

    @Override
    public Comprobante save(Comprobante comprobante) {
        LOG.debug("Request to save Comprobante : {}", comprobante);
        return comprobanteRepository.save(comprobante);
    }

    @Override
    public Comprobante update(Comprobante comprobante) {
        LOG.debug("Request to update Comprobante : {}", comprobante);
        return comprobanteRepository.save(comprobante);
    }

    @Override
    public Optional<Comprobante> partialUpdate(Comprobante comprobante) {
        LOG.debug("Request to partially update Comprobante : {}", comprobante);

        return comprobanteRepository
            .findById(comprobante.getId())
            .map(existingComprobante -> {
                updateIfPresent(existingComprobante::setCodigoComprobante, comprobante.getCodigoComprobante());
                updateIfPresent(existingComprobante::setContenidoQr, comprobante.getContenidoQr());
                updateIfPresent(existingComprobante::setPdfUrl, comprobante.getPdfUrl());
                updateIfPresent(existingComprobante::setFechaEmision, comprobante.getFechaEmision());
                updateIfPresent(existingComprobante::setUsuarioCreacion, comprobante.getUsuarioCreacion());
                updateIfPresent(existingComprobante::setFechaCreacion, comprobante.getFechaCreacion());
                updateIfPresent(existingComprobante::setUsuarioModificacion, comprobante.getUsuarioModificacion());
                updateIfPresent(existingComprobante::setFechaModificacion, comprobante.getFechaModificacion());

                return existingComprobante;
            })
            .map(comprobanteRepository::save);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Comprobante> findAll() {
        LOG.debug("Request to get all Comprobantes");
        return comprobanteRepository.findAll();
    }

    public List<Comprobante> findAllWithEagerRelationships() {
        return comprobanteRepository.findAllWithEagerRelationships();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Comprobante> findOne(Long id) {
        LOG.debug("Request to get Comprobante : {}", id);
        return comprobanteRepository.findOneWithEagerRelationships(id);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Comprobante : {}", id);
        comprobanteRepository.deleteById(id);
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
