package com.mycompany.myapp.service.impl;

import com.mycompany.myapp.domain.ReporteIncidencia;
import com.mycompany.myapp.repository.ReporteIncidenciaRepository;
import com.mycompany.myapp.service.ReporteIncidenciaService;
import java.util.Optional;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.ReporteIncidencia}.
 */
@Service
@Transactional
public class ReporteIncidenciaServiceImpl implements ReporteIncidenciaService {

    private static final Logger LOG = LoggerFactory.getLogger(ReporteIncidenciaServiceImpl.class);

    private final ReporteIncidenciaRepository reporteIncidenciaRepository;

    public ReporteIncidenciaServiceImpl(ReporteIncidenciaRepository reporteIncidenciaRepository) {
        this.reporteIncidenciaRepository = reporteIncidenciaRepository;
    }

    @Override
    public ReporteIncidencia save(ReporteIncidencia reporteIncidencia) {
        LOG.debug("Request to save ReporteIncidencia : {}", reporteIncidencia);
        return reporteIncidenciaRepository.save(reporteIncidencia);
    }

    @Override
    public ReporteIncidencia update(ReporteIncidencia reporteIncidencia) {
        LOG.debug("Request to update ReporteIncidencia : {}", reporteIncidencia);
        return reporteIncidenciaRepository.save(reporteIncidencia);
    }

    @Override
    public Optional<ReporteIncidencia> partialUpdate(ReporteIncidencia reporteIncidencia) {
        LOG.debug("Request to partially update ReporteIncidencia : {}", reporteIncidencia);

        return reporteIncidenciaRepository
            .findById(reporteIncidencia.getId())
            .map(existingReporteIncidencia -> {
                updateIfPresent(existingReporteIncidencia::setTipoIncidencia, reporteIncidencia.getTipoIncidencia());
                updateIfPresent(existingReporteIncidencia::setMensaje, reporteIncidencia.getMensaje());
                updateIfPresent(existingReporteIncidencia::setEstadoRevision, reporteIncidencia.getEstadoRevision());
                updateIfPresent(existingReporteIncidencia::setUsuarioCreacion, reporteIncidencia.getUsuarioCreacion());
                updateIfPresent(existingReporteIncidencia::setFechaCreacion, reporteIncidencia.getFechaCreacion());
                updateIfPresent(existingReporteIncidencia::setUsuarioModificacion, reporteIncidencia.getUsuarioModificacion());
                updateIfPresent(existingReporteIncidencia::setFechaModificacion, reporteIncidencia.getFechaModificacion());

                return existingReporteIncidencia;
            })
            .map(reporteIncidenciaRepository::save);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReporteIncidencia> findAll(Pageable pageable) {
        LOG.debug("Request to get all ReporteIncidencias");
        return reporteIncidenciaRepository.findAll(pageable);
    }

    public Page<ReporteIncidencia> findAllWithEagerRelationships(Pageable pageable) {
        return reporteIncidenciaRepository.findAllWithEagerRelationships(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ReporteIncidencia> findOne(Long id) {
        LOG.debug("Request to get ReporteIncidencia : {}", id);
        return reporteIncidenciaRepository.findOneWithEagerRelationships(id);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete ReporteIncidencia : {}", id);
        reporteIncidenciaRepository.deleteById(id);
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
