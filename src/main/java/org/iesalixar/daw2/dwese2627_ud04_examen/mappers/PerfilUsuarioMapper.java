package org.iesalixar.daw2.dwese2627_ud04_examen.mappers;

import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Usuario;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.PerfilUsuario;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.PerfilUsuarioFormularioDTO;

public class PerfilUsuarioMapper {

    public static PerfilUsuarioFormularioDTO toFormularioDTO(Usuario usuario, PerfilUsuario perfil) {
        if (usuario == null) {
            return null;
        }

        PerfilUsuarioFormularioDTO dto = new PerfilUsuarioFormularioDTO();
        dto.setIdUsuario(usuario.getId());
        dto.setCorreo(usuario.getCorreo());

        if (perfil != null) {
            dto.setNombre(perfil.getNombre());
            dto.setApellidos(perfil.getApellidos());
            dto.setTelefono(perfil.getTelefono());
            dto.setImagenPerfil(perfil.getImagenPerfil());
            dto.setBiografia(perfil.getBiografia());
            dto.setIdioma(perfil.getIdioma());
        }

        return dto;
    }

    public static PerfilUsuario toNuevaEntidad(PerfilUsuarioFormularioDTO dto, Usuario usuario) {
        if (dto == null || usuario == null) {
            return null;
        }

        PerfilUsuario perfil = new PerfilUsuario();

        perfil.setUsuario(usuario);

        perfil.setId(usuario.getId());

        perfil.setNombre(dto.getNombre());
        perfil.setApellidos(dto.getApellidos());
        perfil.setTelefono(dto.getTelefono());
        perfil.setImagenPerfil(dto.getImagenPerfil());
        perfil.setBiografia(dto.getBiografia());
        perfil.setIdioma(dto.getIdioma());

        return perfil;
    }

    public static void copiarEnEntidad(PerfilUsuarioFormularioDTO dto, PerfilUsuario perfil) {
        if (dto == null || perfil == null) {
            return;
        }

        perfil.setNombre(dto.getNombre());
        perfil.setApellidos(dto.getApellidos());
        perfil.setTelefono(dto.getTelefono());
        perfil.setImagenPerfil(dto.getImagenPerfil());
        perfil.setBiografia(dto.getBiografia());
        perfil.setIdioma(dto.getIdioma());

    }
}
