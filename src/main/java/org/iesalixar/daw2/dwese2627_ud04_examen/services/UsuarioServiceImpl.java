package org.iesalixar.daw2.dwese2627_ud04_examen.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import jakarta.transaction.Transactional;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Rol;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Usuario;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.RecursoDuplicadoException;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.RecursoNoEncontradoException;
import org.iesalixar.daw2.dwese2627_ud04_examen.daos.UsuarioDAO;
import org.iesalixar.daw2.dwese2627_ud04_examen.daos.RolDAO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UsuarioCrearDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UsuarioDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UsuarioDetalleDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UsuarioActualizarDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.mappers.UsuarioMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

@Service
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    private static final Logger logger = LoggerFactory.getLogger(UsuarioServiceImpl.class);

    private static final int DIAS_CADUCIDAD_CONTRASENA = 90;

    @Autowired
    private UsuarioDAO usuarioDAO;

    @Autowired
    private RolDAO rolDAO;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Page<UsuarioDTO> list(Pageable pageable) {
        logger.info("Listing usuarios with pagination: {}", pageable);

        Page<UsuarioDTO> usuarios = usuarioDAO.findAll(pageable).map(UsuarioMapper::toDTO);

        logger.info("Retrieved {} usuarios from a total of {}.",
                usuarios.getNumberOfElements(), usuarios.getTotalElements());

        return usuarios;
    }

    @Override
    public List<Rol> listarTodosRoles() {
        logger.info("Listing all roles for usuario selection.");

        List<Rol> roles = rolDAO.listarTodosRoles();

        logger.info("Retrieved {} roles for usuario selection.", roles.size());

        return roles;
    }

    @Override
    public UsuarioActualizarDTO obtenerParaEditar(Long id) {
        logger.info("Retrieving usuario with id: {} for editing.", id);

        Usuario usuario = usuarioDAO.obtenerUsuarioPorId(id)
                .orElseThrow(() -> {
                    logger.warn("Usuario with id: {} not found.", id);
                    return new RecursoNoEncontradoException("usuario", "id", id);
                });

        return UsuarioMapper.toActualizarDTO(usuario);
    }

    @Override
    public void create(UsuarioCrearDTO dto) {
        logger.info("Creating a new usuario.");

        if (usuarioDAO.existeUsuarioPorNombreUsuario(dto.getCorreo())) {
            logger.warn("Cannot create usuario: correo already exists.");
            throw new RecursoDuplicadoException("usuario", "correo", dto.getCorreo());
        }

        aplicarCaducidadContrasena(dto);

        HashSet<Rol> roles = new HashSet<>(rolDAO.buscarPorIds(dto.getIdsRoles()));

        logger.info("Retrieved {} roles for the new usuario.", roles.size());

        Usuario usuario = UsuarioMapper.toEntity(dto, roles);

        usuario.setHashContrasena(passwordEncoder.encode(dto.getHashContrasena()));
        usuarioDAO.insertarUsuario(usuario);

        logger.info("Usuario creation completed for id: {}", usuario.getId());
    }

    @Override
    public void update(UsuarioActualizarDTO dto) {
        logger.info("Updating usuario with id: {}", dto.getId());

        if (usuarioDAO.existeUsuarioPorNombreUsuarioYNoId(dto.getCorreo(), dto.getId())) {
            logger.warn("Cannot update usuario with id: {}. Email already exists.", dto.getId());
            throw new RecursoDuplicadoException("usuario", "correo", dto.getCorreo());
        }

        Usuario usuario = usuarioDAO.obtenerUsuarioPorId(dto.getId())
                .orElseThrow(() -> {
                    logger.warn("Usuario with id: {} not found.", dto.getId());
                    return new RecursoNoEncontradoException("usuario", "id", dto.getId());
                });

        aplicarCaducidadContrasena(dto);

        HashSet<Rol> roles = new HashSet<>(rolDAO.buscarPorIds(dto.getIdsRoles()));

        logger.info("Retrieved {} roles for usuario with id: {}", roles.size(), dto.getId());

        String hash = usuario.getHashContrasena();
        if (dto.getHashContrasena() != null && !dto.getHashContrasena().isBlank()) {
            hash = passwordEncoder.encode(dto.getHashContrasena());
            dto.setUltimoCambioContrasena(LocalDateTime.now());
            dto.setFechaCaducidadContrasena(LocalDateTime.now().plusDays(DIAS_CADUCIDAD_CONTRASENA));
        } else {
            dto.setUltimoCambioContrasena(usuario.getUltimoCambioContrasena());
            dto.setFechaCaducidadContrasena(usuario.getFechaCaducidadContrasena());
        }
        UsuarioMapper.copiarEnEntidad(dto, usuario, roles);
        usuario.setHashContrasena(hash);

        usuarioDAO.actualizarUsuario(usuario);

        logger.info("Usuario update completed for id: {}", usuario.getId());
    }

    @Override
    public void delete(Long id) {
        logger.info("Deleting usuario with id: {}", id);

        if (usuarioDAO.obtenerUsuarioPorId(id).isEmpty()) {
            logger.warn("Cannot delete usuario. Usuario with id: {} not found.", id);
            throw new RecursoNoEncontradoException("usuario", "id", id);
        }

        usuarioDAO.eliminarUsuario(id);

        logger.info("Usuario deletion completed for id: {}", id);
    }

    @Override
    public UsuarioDetalleDTO obtenerDetalle(Long id) {
        logger.info("Retrieving details for usuario with id: {}", id);

        Usuario usuario = usuarioDAO.obtenerUsuarioPorId(id)
                .orElseThrow(() -> {
                    logger.warn("Usuario with id: {} not found.", id);
                    return new RecursoNoEncontradoException("usuario", "id", id);
                });

        return UsuarioMapper.toDetalleDTO(usuario);
    }

    private void aplicarCaducidadContrasena(UsuarioCrearDTO dto) {
        logger.debug("Applying password expiry policy to usuario creation.");

        LocalDateTime ultimoCambioContrasena = dto.getUltimoCambioContrasena();

        if (ultimoCambioContrasena == null) {
            ultimoCambioContrasena = LocalDateTime.now();
            dto.setUltimoCambioContrasena(ultimoCambioContrasena);
        }

        dto.setFechaCaducidadContrasena(ultimoCambioContrasena.plusDays(DIAS_CADUCIDAD_CONTRASENA));
    }

    private void aplicarCaducidadContrasena(UsuarioActualizarDTO dto) {
        logger.debug("Applying password expiry policy to usuario with id: {}", dto.getId());

        LocalDateTime ultimoCambioContrasena = dto.getUltimoCambioContrasena();

        if (ultimoCambioContrasena == null) {
            ultimoCambioContrasena = LocalDateTime.now();
            dto.setUltimoCambioContrasena(ultimoCambioContrasena);
        }

        dto.setFechaCaducidadContrasena(ultimoCambioContrasena.plusDays(DIAS_CADUCIDAD_CONTRASENA));
    }
}
