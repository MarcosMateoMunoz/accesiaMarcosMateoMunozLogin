package org.iesalixar.daw2.dwese2627_ud04_examen.services;

import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TipoEntradaService {

    Page<TipoEntradaDTO> list(Pageable pageable, String correo);

    List<EstablecimientoDTO> listarEstablecimientosParaSelect(String correo);

    TipoEntradaActualizarDTO obtenerParaEditar(Long id, String correo);

    void create(TipoEntradaCrearDTO dto, String correo);

    void update(TipoEntradaActualizarDTO dto, String correo);

    void delete(Long id, String correo);

    TipoEntradaDetalleDTO obtenerDetalle(Long id, String correo);
}
