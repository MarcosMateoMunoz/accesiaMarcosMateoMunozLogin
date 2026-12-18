package org.iesalixar.daw2.dwese2627_ud04_examen.services;

import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.PerfilUsuarioFormularioDTO;
import org.springframework.web.multipart.MultipartFile;

public interface PerfilUsuarioService {

    PerfilUsuarioFormularioDTO obtenerFormularioPorCorreo(String correo);

    void actualizarPerfil(PerfilUsuarioFormularioDTO perfilDto, MultipartFile archivoImagenPerfil, String correo);
}
