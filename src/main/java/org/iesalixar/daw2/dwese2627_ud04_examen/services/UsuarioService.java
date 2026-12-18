package org.iesalixar.daw2.dwese2627_ud04_examen.services;

import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Rol;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UsuarioCrearDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UsuarioDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UsuarioDetalleDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UsuarioActualizarDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UsuarioService {

    Page<UsuarioDTO> list(Pageable pageable);

    List<Rol> listarTodosRoles();

    UsuarioActualizarDTO obtenerParaEditar(Long id);

    void create(UsuarioCrearDTO dto);

    void update(UsuarioActualizarDTO dto);

    void delete(Long id);

    UsuarioDetalleDTO obtenerDetalle(Long id);
}
