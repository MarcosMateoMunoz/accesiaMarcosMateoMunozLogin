package org.iesalixar.daw2.dwese2627_ud04_examen.services;

import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.EstablecimientoCrearDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.EstablecimientoDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.EstablecimientoDetalleDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.EstablecimientoActualizarDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EstablecimientoService {

    Page<EstablecimientoDTO> list(Pageable pageable, String correo);

    EstablecimientoActualizarDTO obtenerParaEditar(Long id, String correo);

    void create(EstablecimientoCrearDTO dto, String correo);

    void update(EstablecimientoActualizarDTO dto, String correo);

    void delete(Long id, String correo);

    EstablecimientoDetalleDTO obtenerDetalle(Long id, String correo);
}
