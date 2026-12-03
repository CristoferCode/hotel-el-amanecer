package com.mycompany.myapp.service.impl;

import com.mycompany.myapp.domain.Habitacion;
import com.mycompany.myapp.repository.HabitacionRepository;
import com.mycompany.myapp.service.HabitacionService;
import java.util.Optional;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.Habitacion}.
 */
@Service
@Transactional
public class HabitacionServiceImpl implements HabitacionService {

    private static final Logger LOG = LoggerFactory.getLogger(HabitacionServiceImpl.class);

    private final HabitacionRepository habitacionRepository;

    public HabitacionServiceImpl(HabitacionRepository habitacionRepository) {
        this.habitacionRepository = habitacionRepository;
    }

    @Override
    public Habitacion save(Habitacion habitacion) {
        LOG.debug("Request to save Habitacion : {}", habitacion);
        return habitacionRepository.save(habitacion);
    }

    @Override
    public Habitacion update(Habitacion habitacion) {
        LOG.debug("Request to update Habitacion : {}", habitacion);
        return habitacionRepository.save(habitacion);
    }

    @Override
    public Optional<Habitacion> partialUpdate(Habitacion habitacion) {
        LOG.debug("Request to partially update Habitacion : {}", habitacion);

        return habitacionRepository
            .findById(habitacion.getId())
            .map(existingHabitacion -> {
                updateIfPresent(existingHabitacion::setTipoHabitacion, habitacion.getTipoHabitacion());
                updateIfPresent(existingHabitacion::setNumero, habitacion.getNumero());
                updateIfPresent(existingHabitacion::setCapacidad, habitacion.getCapacidad());
                updateIfPresent(existingHabitacion::setPrecioPorNoche, habitacion.getPrecioPorNoche());
                updateIfPresent(existingHabitacion::setEstado, habitacion.getEstado());
                updateIfPresent(existingHabitacion::setFechaFinLimpieza, habitacion.getFechaFinLimpieza());
                updateIfPresent(existingHabitacion::setUsuarioCreacion, habitacion.getUsuarioCreacion());
                updateIfPresent(existingHabitacion::setFechaCreacion, habitacion.getFechaCreacion());
                updateIfPresent(existingHabitacion::setUsuarioModificacion, habitacion.getUsuarioModificacion());
                updateIfPresent(existingHabitacion::setFechaModificacion, habitacion.getFechaModificacion());

                return existingHabitacion;
            })
            .map(habitacionRepository::save);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Habitacion> findOne(Long id) {
        LOG.debug("Request to get Habitacion : {}", id);
        return habitacionRepository.findById(id);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Habitacion : {}", id);
        habitacionRepository.deleteById(id);
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
