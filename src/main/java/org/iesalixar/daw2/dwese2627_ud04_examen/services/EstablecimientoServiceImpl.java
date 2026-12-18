package org.iesalixar.daw2.dwese2627_ud04_examen.services;

import org.iesalixar.daw2.dwese2627_ud04_examen.daos.UsuarioDAO;
import org.springframework.security.access.AccessDeniedException;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Establecimiento;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.RecursoDuplicadoException;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.RecursoNoEncontradoException;
import org.iesalixar.daw2.dwese2627_ud04_examen.daos.EstablecimientoDAO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.EstablecimientoCrearDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.EstablecimientoDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.EstablecimientoDetalleDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.EstablecimientoActualizarDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.mappers.EstablecimientoMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EstablecimientoServiceImpl implements EstablecimientoService {

    private static final Logger logger = LoggerFactory.getLogger(EstablecimientoServiceImpl.class);

    @Autowired
    private EstablecimientoDAO establecimientoDAO;

    @Autowired
    private UsuarioDAO usuarioDAO;

    @Override
    public Page<EstablecimientoDTO> list(Pageable pageable, String correo) {
        logger.info("Listing establecimientos with pagination: {}", pageable);

        Page<EstablecimientoDTO> establecimientos = establecimientoDAO.findAll(pageable, correo)
                .map(EstablecimientoMapper::toDTO);

        logger.info("Retrieved {} establecimientos from a total of {}.",
                establecimientos.getNumberOfElements(), establecimientos.getTotalElements());

        return establecimientos;
    }

    @Override
    public EstablecimientoActualizarDTO obtenerParaEditar(Long id, String correo) {
        logger.info("Retrieving establecimiento with id: {} for editing.", id);

        Establecimiento establecimiento = establecimientoDAO.obtenerEstablecimientoPorId(id)
                .orElseThrow(() -> {
                    logger.warn("Establecimiento with id: {} not found.", id);
                    return new RecursoNoEncontradoException("establecimiento", "id", id);
                });

        checkOwner(establecimiento, correo);

        EstablecimientoActualizarDTO dto = EstablecimientoMapper.toActualizarDTO(establecimiento);

        logger.info("Retrieved establecimiento with id: {} for editing.", id);

        return dto;
    }

    @Override
    public void create(EstablecimientoCrearDTO dto, String correo) {
        logger.info("Creating a new establecimiento with direccion: {} and nombre: {}.",
                dto.getDireccion(), dto.getNombre());

        if (establecimientoDAO.existeEstablecimientoPorDireccion(dto.getDireccion(), dto.getNombre())) {
            logger.warn("Cannot create establecimiento. Code: {} already exists.", dto.getDireccion());
            throw new RecursoDuplicadoException("establecimiento", "direccion", dto.getDireccion());
        }

        Establecimiento establecimiento = EstablecimientoMapper.toEntity(dto);

        establecimiento.setUsuario(usuarioDAO.buscarPorCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("usuario", "correo", correo)));
        establecimientoDAO.insertarEstablecimiento(establecimiento);

        logger.info("Establecimiento creation completed for id: {}", establecimiento.getId());
    }

    @Override
    public void update(EstablecimientoActualizarDTO dto, String correo) {
        logger.info("Updating establecimiento with id: {}", dto.getId());

        Establecimiento establecimiento = establecimientoDAO.obtenerEstablecimientoPorId(dto.getId())
                .orElseThrow(() -> {
                    logger.warn("Establecimiento with id: {} not found.", dto.getId());
                    return new RecursoNoEncontradoException("establecimiento", "id", dto.getId());
                });
        checkOwner(establecimiento, correo);

        if (establecimientoDAO.existeEstablecimientoPorDireccionYNoId(dto.getDireccion(), dto.getNombre(), dto.getId())) {
            logger.warn("Cannot update establecimiento with id: {}. Code: {} already exists.",
                    dto.getId(), dto.getDireccion());
            throw new RecursoDuplicadoException("establecimiento", "direccion", dto.getDireccion());
        }

        EstablecimientoMapper.copiarEnEntidad(dto, establecimiento);

        establecimientoDAO.actualizarEstablecimiento(establecimiento);

        logger.info("Establecimiento update completed for id: {}", establecimiento.getId());
    }

    @Override
    public void delete(Long id, String correo) {
        logger.info("Deleting establecimiento with id: {}", id);

        Establecimiento establecimiento = establecimientoDAO.obtenerEstablecimientoPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("establecimiento", "id", id));
        checkOwner(establecimiento, correo);

        establecimientoDAO.eliminarEstablecimiento(id);

        logger.info("Establecimiento deletion completed for id: {}", id);
    }

    @Override
    public EstablecimientoDetalleDTO obtenerDetalle(Long id, String correo) {
        logger.info("Retrieving details for establecimiento with id: {}", id);

        Establecimiento establecimiento = establecimientoDAO.obtenerEstablecimientoPorId(id)
                .orElseThrow(() -> {
                    logger.warn("Establecimiento with id: {} not found.", id);
                    return new RecursoNoEncontradoException("establecimiento", "id", id);
                });

        checkOwner(establecimiento, correo);

        EstablecimientoDetalleDTO dto = EstablecimientoMapper.toDetalleDTO(establecimiento);

        logger.info("Retrieved details for establecimiento with id: {}", id);

        return dto;
    }

    private void checkOwner(Establecimiento establecimiento, String correo) {
        if (establecimiento.getUsuario() == null || !establecimiento.getUsuario().getCorreo().equalsIgnoreCase(correo)) {
            throw new AccessDeniedException("El establecimiento no pertenece al usuario logueado");
        }
    }
}
