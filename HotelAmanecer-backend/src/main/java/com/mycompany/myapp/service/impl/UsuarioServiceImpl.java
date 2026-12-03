package com.mycompany.myapp.service.impl;

import com.mycompany.myapp.domain.Usuario;
import com.mycompany.myapp.repository.UsuarioRepository;
import com.mycompany.myapp.service.UsuarioService;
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
 * Service Implementation for managing {@link com.mycompany.myapp.domain.Usuario}.
 */
@Service
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    private static final Logger LOG = LoggerFactory.getLogger(UsuarioServiceImpl.class);

    private final UsuarioRepository usuarioRepository;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public Usuario save(Usuario usuario) {
        LOG.debug("Request to save Usuario : {}", usuario);
        return usuarioRepository.save(usuario);
    }

    @Override
    public Usuario update(Usuario usuario) {
        LOG.debug("Request to update Usuario : {}", usuario);
        return usuarioRepository.save(usuario);
    }

    @Override
    public Optional<Usuario> partialUpdate(Usuario usuario) {
        LOG.debug("Request to partially update Usuario : {}", usuario);

        return usuarioRepository
            .findById(usuario.getId())
            .map(existingUsuario -> {
                updateIfPresent(existingUsuario::setNombres, usuario.getNombres());
                updateIfPresent(existingUsuario::setApellidos, usuario.getApellidos());
                updateIfPresent(existingUsuario::setCorreo, usuario.getCorreo());
                updateIfPresent(existingUsuario::setEstado, usuario.getEstado());
                updateIfPresent(existingUsuario::setIntentosFallidos, usuario.getIntentosFallidos());
                updateIfPresent(existingUsuario::setUsuarioCreacion, usuario.getUsuarioCreacion());
                updateIfPresent(existingUsuario::setFechaCreacion, usuario.getFechaCreacion());
                updateIfPresent(existingUsuario::setUsuarioModificacion, usuario.getUsuarioModificacion());
                updateIfPresent(existingUsuario::setFechaModificacion, usuario.getFechaModificacion());

                return existingUsuario;
            })
            .map(usuarioRepository::save);
    }

    public Page<Usuario> findAllWithEagerRelationships(Pageable pageable) {
        return usuarioRepository.findAllWithEagerRelationships(pageable);
    }

    /**
     *  Get all the usuarios where UsuarioTemporal is {@code null}.
     *  @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<Usuario> findAllWhereUsuarioTemporalIsNull() {
        LOG.debug("Request to get all usuarios where UsuarioTemporal is null");
        return StreamSupport.stream(usuarioRepository.findAll().spliterator(), false)
            .filter(usuario -> usuario.getUsuarioTemporal() == null)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> findOne(Long id) {
        LOG.debug("Request to get Usuario : {}", id);
        return usuarioRepository.findOneWithEagerRelationships(id);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Usuario : {}", id);
        usuarioRepository.deleteById(id);
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
