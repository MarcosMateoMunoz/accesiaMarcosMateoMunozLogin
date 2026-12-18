package org.iesalixar.daw2.dwese2627_ud04_examen.mappers;

import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UsuarioCrearDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UsuarioActualizarDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Rol;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Usuario;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.PerfilUsuario;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UsuarioDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UsuarioDetalleDTO;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class UsuarioMapper {

    public static UsuarioDTO toDTO(Usuario entity) {
        if (entity == null) return null;

        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(entity.getId());
        dto.setCorreo(entity.getCorreo());
        dto.setActivo(entity.getActivo());
        dto.setCuentaNoBloqueada(entity.getCuentaNoBloqueada());
        dto.setUltimoCambioContrasena(entity.getUltimoCambioContrasena());
        dto.setFechaCaducidadContrasena(entity.getFechaCaducidadContrasena());
        dto.setIntentosFallidos(entity.getIntentosFallidos());
        dto.setCorreoVerificado(entity.getCorreoVerificado());
        dto.setDebeCambiarContrasena(entity.getDebeCambiarContrasena());

        if (entity.getRoles() != null && !entity.getRoles().isEmpty()) {
            Set<String> rolNames = entity.getRoles().stream()
                    .map(Rol::getNombre)
                    .collect(Collectors.toSet());
            dto.setRoles(rolNames);
        } else {
            dto.setRoles(new HashSet<>());
        }

        return dto;
    }

    public static List<UsuarioDTO> toDTOList(List<Usuario> entities) {
        if (entities == null) return List.of();
        return entities.stream().map(UsuarioMapper::toDTO).toList();
    }

    public static UsuarioDetalleDTO toDetalleDTO(Usuario entity) {
        if (entity == null) return null;

        UsuarioDetalleDTO dto = new UsuarioDetalleDTO();
        dto.setId(entity.getId());
        dto.setCorreo(entity.getCorreo());
        dto.setActivo(entity.getActivo());
        dto.setCuentaNoBloqueada(entity.getCuentaNoBloqueada());
        dto.setUltimoCambioContrasena(entity.getUltimoCambioContrasena());
        dto.setFechaCaducidadContrasena(entity.getFechaCaducidadContrasena());
        dto.setIntentosFallidos(entity.getIntentosFallidos());
        dto.setCorreoVerificado(entity.getCorreoVerificado());
        dto.setDebeCambiarContrasena(entity.getDebeCambiarContrasena());

        PerfilUsuario perfil = entity.getPerfil();

        if (perfil != null) {
            dto.setNombre(perfil.getNombre());
            dto.setApellidos(perfil.getApellidos());
            dto.setTelefono(perfil.getTelefono());
            dto.setImagenPerfil(perfil.getImagenPerfil());
            dto.setBiografia(perfil.getBiografia());
            dto.setIdioma(perfil.getIdioma());
        }

        if (entity.getRoles() != null && !entity.getRoles().isEmpty()) {
            Set<String> rolNames = entity.getRoles().stream()
                    .map(Rol::getNombre)
                    .collect(Collectors.toSet());
            dto.setRoles(rolNames);
        } else {
            dto.setRoles(new HashSet<>());
        }

        return dto;
    }

    public static UsuarioActualizarDTO toActualizarDTO(Usuario entity) {
        if (entity == null) return null;

        UsuarioActualizarDTO dto = new UsuarioActualizarDTO();
        dto.setId(entity.getId());
        dto.setCorreo(entity.getCorreo());
        dto.setActivo(entity.getActivo());
        dto.setCuentaNoBloqueada(entity.getCuentaNoBloqueada());
        dto.setUltimoCambioContrasena(entity.getUltimoCambioContrasena());
        dto.setFechaCaducidadContrasena(entity.getFechaCaducidadContrasena());
        dto.setIntentosFallidos(entity.getIntentosFallidos());
        dto.setCorreoVerificado(entity.getCorreoVerificado());
        dto.setDebeCambiarContrasena(entity.getDebeCambiarContrasena());

        if (entity.getRoles() != null) {
            Set<Long> idsRoles = entity.getRoles().stream()
                    .map(Rol::getId)
                    .collect(Collectors.toSet());
            dto.setIdsRoles(idsRoles);
        }

        return dto;
    }

    public static Usuario toEntity(UsuarioCrearDTO dto) {
        if (dto == null) return null;

        Usuario e = new Usuario();
        e.setCorreo(dto.getCorreo());
        e.setHashContrasena(dto.getHashContrasena());
        e.setActivo(dto.getActivo());
        e.setCuentaNoBloqueada(dto.getCuentaNoBloqueada());
        e.setUltimoCambioContrasena(dto.getUltimoCambioContrasena());
        e.setFechaCaducidadContrasena(dto.getFechaCaducidadContrasena());
        e.setIntentosFallidos(dto.getIntentosFallidos());
        e.setCorreoVerificado(dto.getCorreoVerificado());
        e.setDebeCambiarContrasena(dto.getDebeCambiarContrasena());
        return e;
    }

    public static Usuario toEntity(UsuarioActualizarDTO dto) {
        if (dto == null) return null;

        Usuario e = new Usuario();
        e.setId(dto.getId());
        e.setCorreo(dto.getCorreo());
        e.setHashContrasena(dto.getHashContrasena());
        e.setActivo(dto.getActivo());
        e.setCuentaNoBloqueada(dto.getCuentaNoBloqueada());
        e.setUltimoCambioContrasena(dto.getUltimoCambioContrasena());
        e.setFechaCaducidadContrasena(dto.getFechaCaducidadContrasena());
        e.setIntentosFallidos(dto.getIntentosFallidos());
        e.setCorreoVerificado(dto.getCorreoVerificado());
        e.setDebeCambiarContrasena(dto.getDebeCambiarContrasena());
        return e;
    }

    public static void copiarEnEntidad(UsuarioActualizarDTO dto, Usuario entity) {
        if (dto == null || entity == null) return;

        entity.setCorreo(dto.getCorreo());
        entity.setHashContrasena(dto.getHashContrasena());
        entity.setActivo(dto.getActivo());
        entity.setCuentaNoBloqueada(dto.getCuentaNoBloqueada());
        entity.setUltimoCambioContrasena(dto.getUltimoCambioContrasena());
        entity.setFechaCaducidadContrasena(dto.getFechaCaducidadContrasena());
        entity.setIntentosFallidos(dto.getIntentosFallidos());
        entity.setCorreoVerificado(dto.getCorreoVerificado());
        entity.setDebeCambiarContrasena(dto.getDebeCambiarContrasena());

    }

    public static Usuario toEntity(UsuarioCrearDTO dto, Set<Rol> roles) {
        if (dto == null) return null;

        Usuario e = toEntity(dto);
        e.setRoles(roles);
        return e;
    }

    public static Usuario toEntity(UsuarioActualizarDTO dto, Set<Rol> roles) {
        if (dto == null) return null;

        Usuario e = toEntity(dto);
        e.setRoles(roles);
        return e;
    }

    public static void copiarEnEntidad(UsuarioActualizarDTO dto, Usuario entity, Set<Rol> roles) {
        if (dto == null || entity == null) return;

        copiarEnEntidad(dto, entity);
        entity.setRoles(roles);
    }
}
