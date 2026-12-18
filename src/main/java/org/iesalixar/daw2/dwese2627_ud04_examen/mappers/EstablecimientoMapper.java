package org.iesalixar.daw2.dwese2627_ud04_examen.mappers;

import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.TipoEntradaDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.EstablecimientoCrearDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.EstablecimientoDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.EstablecimientoDetalleDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.TipoEntrada;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Establecimiento;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.EstablecimientoActualizarDTO;

import java.util.List;

public class EstablecimientoMapper {

    public static EstablecimientoDTO toDTO(Establecimiento entity) {
        if (entity == null) return null;
        EstablecimientoDTO dto = new EstablecimientoDTO();
        dto.setId(entity.getId());
        dto.setDireccion(entity.getDireccion());
        dto.setNombre(entity.getNombre());
        dto.setAforoMaximo(entity.getAforoMaximo());
        return dto;
    }

    public static List<EstablecimientoDTO> toDTOList(List<Establecimiento> entities) {
        if (entities == null) return List.of();
        return entities.stream().map(EstablecimientoMapper::toDTO).toList();
    }

    public static EstablecimientoDetalleDTO toDetalleDTO(Establecimiento entity) {
        if (entity == null) return null;

        EstablecimientoDetalleDTO dto = new EstablecimientoDetalleDTO();
        dto.setId(entity.getId());
        dto.setDireccion(entity.getDireccion());
        dto.setNombre(entity.getNombre());
        dto.setAforoMaximo(entity.getAforoMaximo());
        dto.setTiposEntrada(toTipoEntradaList(entity.getTiposEntrada()));
        return dto;
    }

    public static TipoEntradaDTO toTipoEntradaDTO(TipoEntrada p) {
        if (p == null) return null;
        TipoEntradaDTO dto = new TipoEntradaDTO();
        dto.setId(p.getId());
        dto.setNumero(p.getNumero());
        dto.setNombre(p.getNombre());
        dto.setPrecioReferencia(p.getPrecioReferencia());
        dto.setCupo(p.getCupo());
        return dto;
    }

    public static List<TipoEntradaDTO> toTipoEntradaList(List<TipoEntrada> tiposEntrada) {
        if (tiposEntrada == null) return List.of();
        return tiposEntrada.stream().map(EstablecimientoMapper::toTipoEntradaDTO).toList();
    }

    public static EstablecimientoActualizarDTO toActualizarDTO(Establecimiento entity) {
        if (entity == null) return null;
        EstablecimientoActualizarDTO dto = new EstablecimientoActualizarDTO();
        dto.setId(entity.getId());
        dto.setDireccion(entity.getDireccion());
        dto.setNombre(entity.getNombre());
        dto.setAforoMaximo(entity.getAforoMaximo());
        return dto;
    }

    public static Establecimiento toEntity(EstablecimientoCrearDTO dto) {
        if (dto == null) return null;
        Establecimiento e = new Establecimiento();
        e.setDireccion(dto.getDireccion());
        e.setNombre(dto.getNombre());
        e.setAforoMaximo(dto.getAforoMaximo());
        return e;
    }

    public static Establecimiento toEntity(EstablecimientoActualizarDTO dto) {
        if (dto == null) return null;
        Establecimiento e = new Establecimiento();
        e.setId(dto.getId());
        e.setDireccion(dto.getDireccion());
        e.setNombre(dto.getNombre());
        e.setAforoMaximo(dto.getAforoMaximo());
        return e;
    }

    public static void copiarEnEntidad(EstablecimientoActualizarDTO dto, Establecimiento entity) {
        if (dto == null || entity == null) return;
        entity.setDireccion(dto.getDireccion());
        entity.setNombre(dto.getNombre());
        entity.setAforoMaximo(dto.getAforoMaximo());

    }

}
