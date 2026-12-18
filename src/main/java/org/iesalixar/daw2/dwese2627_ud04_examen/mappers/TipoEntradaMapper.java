package org.iesalixar.daw2.dwese2627_ud04_examen.mappers;

import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.TipoEntradaCrearDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.TipoEntradaDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.TipoEntradaDetalleDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.TipoEntradaActualizarDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.TipoEntrada;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Establecimiento;

import java.util.List;

public class TipoEntradaMapper {

    public static TipoEntradaDTO toDTO(TipoEntrada entity) {
        if (entity == null) return null;
        TipoEntradaDTO dto = new TipoEntradaDTO();
        dto.setId(entity.getId());
        dto.setNumero(entity.getNumero());
        dto.setNombre(entity.getNombre());
        dto.setPrecioReferencia(entity.getPrecioReferencia());
        dto.setCupo(entity.getCupo());

        dto.setNombreEstablecimiento(entity.getEstablecimiento().getNombre());
        return dto;
    }

    public static List<TipoEntradaDTO> toDTOList(List<TipoEntrada> entities) {
        if (entities == null) return List.of();
        return entities.stream().map(TipoEntradaMapper::toDTO).toList();
    }

    public static TipoEntradaDetalleDTO toDetalleDTO(TipoEntrada entity) {
        if (entity == null) return null;
        TipoEntradaDetalleDTO dto = new TipoEntradaDetalleDTO();
        dto.setId(entity.getId());
        dto.setNumero(entity.getNumero());
        dto.setNombre(entity.getNombre());
        dto.setPrecioReferencia(entity.getPrecioReferencia());
        dto.setCupo(entity.getCupo());
        dto.setEstablecimiento(EstablecimientoMapper.toDTO(entity.getEstablecimiento()));
        return dto;
    }

    public static TipoEntradaActualizarDTO toActualizarDTO(TipoEntrada entity) {
        if (entity == null) return null;
        TipoEntradaActualizarDTO dto = new TipoEntradaActualizarDTO();
        dto.setId(entity.getId());
        dto.setNumero(entity.getNumero());
        dto.setNombre(entity.getNombre());
        dto.setPrecioReferencia(entity.getPrecioReferencia());
        dto.setCupo(entity.getCupo());
        dto.setIdEstablecimiento(entity.getEstablecimiento() != null ? entity.getEstablecimiento().getId() : null);
        return dto;
    }

    public static TipoEntrada toEntity(TipoEntradaCrearDTO dto) {
        if (dto == null) return null;
        TipoEntrada e = new TipoEntrada();
        e.setNumero(dto.getNumero());
        e.setNombre(dto.getNombre());
        e.setPrecioReferencia(dto.getPrecioReferencia());
        e.setCupo(dto.getCupo());

        Establecimiento establecimiento = new Establecimiento();
        establecimiento.setId(dto.getIdEstablecimiento());
        e.setEstablecimiento(establecimiento);
        return e;
    }

    public static TipoEntrada toEntity(TipoEntradaActualizarDTO dto) {
        if (dto == null) return null;
        TipoEntrada e = new TipoEntrada();
        e.setId(dto.getId());
        e.setNumero(dto.getNumero());
        e.setNombre(dto.getNombre());
        e.setPrecioReferencia(dto.getPrecioReferencia());
        e.setCupo(dto.getCupo());

        Establecimiento establecimiento = new Establecimiento();
        establecimiento.setId(dto.getIdEstablecimiento());
        e.setEstablecimiento(establecimiento);
        return e;
    }

    public static void copiarEnEntidad(TipoEntradaActualizarDTO dto, TipoEntrada entity) {
        if (dto == null || entity == null) return;
        entity.setNumero(dto.getNumero());
        entity.setNombre(dto.getNombre());
        entity.setPrecioReferencia(dto.getPrecioReferencia());
        entity.setCupo(dto.getCupo());

        Establecimiento establecimiento = new Establecimiento();
        establecimiento.setId(dto.getIdEstablecimiento());
        entity.setEstablecimiento(establecimiento);

    }
}
