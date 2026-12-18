package org.iesalixar.daw2.dwese2627_ud04_examen.services;

import org.springframework.security.access.AccessDeniedException;
import org.iesalixar.daw2.dwese2627_ud04_examen.daos.TipoEntradaDAO;
import org.iesalixar.daw2.dwese2627_ud04_examen.daos.EstablecimientoDAO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.*;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.TipoEntrada;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Establecimiento;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.RecursoDuplicadoException;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.RecursoNoEncontradoException;
import org.iesalixar.daw2.dwese2627_ud04_examen.mappers.TipoEntradaMapper;
import org.iesalixar.daw2.dwese2627_ud04_examen.mappers.EstablecimientoMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TipoEntradaServiceImpl implements TipoEntradaService {

    private static final Logger logger = LoggerFactory.getLogger(TipoEntradaServiceImpl.class);

    @Autowired
    private TipoEntradaDAO tipoEntradaDAO;

    @Autowired
    private EstablecimientoDAO establecimientoDAO;

    @Override
    public Page<TipoEntradaDTO> list(Pageable pageable, String correo) {
        logger.info("Listing tiposEntrada with pagination: {}", pageable);

        Page<TipoEntradaDTO> tiposEntrada = tipoEntradaDAO.findAll(pageable, correo)
                .map(TipoEntradaMapper::toDTO);

        logger.info("Retrieved {} tiposEntrada from a total of {}.",
                tiposEntrada.getNumberOfElements(), tiposEntrada.getTotalElements());

        return tiposEntrada;
    }

    @Override
    public List<EstablecimientoDTO> listarEstablecimientosParaSelect(String correo) {
        logger.info("Listing all establecimientos for tipoEntrada selection.");

        List<Establecimiento> listarEstablecimientos = establecimientoDAO.listarPorCorreo(correo);

        List<EstablecimientoDTO> establecimientos = EstablecimientoMapper.toDTOList(listarEstablecimientos);

        logger.info("Retrieved {} establecimientos for tipoEntrada selection.", establecimientos.size());

        return establecimientos;
    }

    @Override
    public TipoEntradaActualizarDTO obtenerParaEditar(Long id, String correo) {
        logger.info("Retrieving tipoEntrada with id: {} for editing.", id);

        TipoEntrada tipoEntrada = tipoEntradaDAO.obtenerTipoEntradaPorId(id)
                .orElseThrow(() -> {
                    logger.warn("TipoEntrada with id: {} not found.", id);
                    return new RecursoNoEncontradoException("tipoEntrada", "id", id);
                });

        checkOwner(tipoEntrada.getEstablecimiento(), correo);

        TipoEntradaActualizarDTO dto = TipoEntradaMapper.toActualizarDTO(tipoEntrada);

        logger.info("Retrieved tipoEntrada with id: {} for editing.", id);

        return dto;
    }

    @Override
    public void create(TipoEntradaCrearDTO dto, String correo) {
        logger.info("Creating a new tipoEntrada with numero: {} and nombre: {}.",
                dto.getNumero(), dto.getNombre());

        Establecimiento establecimiento = establecimientoDAO.obtenerEstablecimientoPorId(dto.getIdEstablecimiento())
                .orElseThrow(() -> new RecursoNoEncontradoException("establecimiento", "id", dto.getIdEstablecimiento()));
        checkOwner(establecimiento, correo);

        if (tipoEntradaDAO.existeTipoEntradaPorNumero(dto.getNumero(), dto.getIdEstablecimiento())) {
            logger.warn("Cannot create tipoEntrada. Code: {} already exists.", dto.getNumero());
            throw new RecursoDuplicadoException("tipoEntrada", "numero", dto.getNumero());
        }

        TipoEntrada tipoEntrada = TipoEntradaMapper.toEntity(dto);
        tipoEntrada.setEstablecimiento(establecimiento);

        tipoEntradaDAO.insertarTipoEntrada(tipoEntrada);

        logger.info("TipoEntrada creation completed for id: {}", tipoEntrada.getId());
    }

    @Override
    public void update(TipoEntradaActualizarDTO dto, String correo) {
        logger.info("Updating tipoEntrada with id: {}", dto.getId());

        TipoEntrada tipoEntrada = tipoEntradaDAO.obtenerTipoEntradaPorId(dto.getId())
                .orElseThrow(() -> {
                    logger.warn("TipoEntrada with id: {} not found.", dto.getId());
                    return new RecursoNoEncontradoException("tipoEntrada", "id", dto.getId());
                });
        checkOwner(tipoEntrada.getEstablecimiento(), correo);

        Establecimiento establecimiento = establecimientoDAO.obtenerEstablecimientoPorId(dto.getIdEstablecimiento())
                .orElseThrow(() -> new RecursoNoEncontradoException("establecimiento", "id", dto.getIdEstablecimiento()));
        checkOwner(establecimiento, correo);

        if (tipoEntradaDAO.existeTipoEntradaPorNumeroYNoId(dto.getNumero(), dto.getIdEstablecimiento(), dto.getId())) {
            logger.warn("Cannot update tipoEntrada with id: {}. Code: {} already exists.",
                    dto.getId(), dto.getNumero());
            throw new RecursoDuplicadoException("tipoEntrada", "numero", dto.getNumero());
        }

        TipoEntradaMapper.copiarEnEntidad(dto, tipoEntrada);
        tipoEntrada.setEstablecimiento(establecimiento);

        tipoEntradaDAO.actualizarTipoEntrada(tipoEntrada);

        logger.info("TipoEntrada update completed for id: {}", tipoEntrada.getId());
    }

    @Override
    public void delete(Long id, String correo) {
        logger.info("Deleting tipoEntrada with id: {}", id);

        TipoEntrada tipoEntrada = tipoEntradaDAO.obtenerTipoEntradaPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("tipoEntrada", "id", id));
        checkOwner(tipoEntrada.getEstablecimiento(), correo);

        tipoEntradaDAO.eliminarTipoEntrada(id);

        logger.info("TipoEntrada deletion completed for id: {}", id);
    }

    @Override
    public TipoEntradaDetalleDTO obtenerDetalle(Long id, String correo) {
        logger.info("Retrieving details for tipoEntrada with id: {}", id);

        TipoEntrada tipoEntrada = tipoEntradaDAO.obtenerTipoEntradaPorId(id)
                .orElseThrow(() -> {
                    logger.warn("TipoEntrada with id: {} not found.", id);
                    return new RecursoNoEncontradoException("tipoEntrada", "id", id);
                });

        checkOwner(tipoEntrada.getEstablecimiento(), correo);

        TipoEntradaDetalleDTO dto = TipoEntradaMapper.toDetalleDTO(tipoEntrada);

        logger.info("Retrieved details for tipoEntrada with id: {}", id);

        return dto;
    }

    private void checkOwner(Establecimiento establecimiento, String correo) {
        if (establecimiento.getUsuario() == null || !establecimiento.getUsuario().getCorreo().equalsIgnoreCase(correo)) {
            throw new AccessDeniedException("El establecimiento no pertenece al usuario logueado");
        }
    }
}
