package org.iesalixar.daw2.dwese2627_ud04_examen.services;

import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Usuario;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.PerfilUsuario;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.RecursoNoEncontradoException;
import org.iesalixar.daw2.dwese2627_ud04_examen.daos.UsuarioDAO;
import org.iesalixar.daw2.dwese2627_ud04_examen.daos.PerfilUsuarioDAO;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.ArchivoInvalidoException;
import org.iesalixar.daw2.dwese2627_ud04_examen.mappers.PerfilUsuarioMapper;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.PerfilUsuarioFormularioDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

@Service
@Transactional
public class PerfilUsuarioServiceImpl implements PerfilUsuarioService {

    private static final Logger logger = LoggerFactory.getLogger(PerfilUsuarioServiceImpl.class);

    private static final long TAMANO_MAXIMO_IMAGEN = 2 * 1024 * 1024;

    @Autowired
    private UsuarioDAO usuarioDAO;

    @Autowired
    private PerfilUsuarioDAO perfilUsuarioDAO;

    @Autowired
    private AlmacenamientoArchivosService almacenamientoArchivosService;

    @Override
    public PerfilUsuarioFormularioDTO obtenerFormularioPorCorreo(String correo) {
        Usuario usuario = usuarioDAO.buscarPorCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("usuario", "correo", correo));

        Optional<PerfilUsuario> perfilOpt = perfilUsuarioDAO.buscarPorIdUsuario(usuario.getId());
        PerfilUsuario perfil = perfilOpt.orElse(null);

        return PerfilUsuarioMapper.toFormularioDTO(usuario, perfil);
    }

    @Override
    public void actualizarPerfil(PerfilUsuarioFormularioDTO perfilDto, MultipartFile archivoImagenPerfil, String correo) {
        Usuario usuario = usuarioDAO.buscarPorCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("usuario", "correo", correo));
        Long idUsuario = usuario.getId();
        perfilDto.setIdUsuario(idUsuario);
        perfilDto.setCorreo(usuario.getCorreo());
        logger.info("Actualizando perfil para idUsuario={}", idUsuario);


        PerfilUsuario perfil = perfilUsuarioDAO.buscarPorIdUsuario(idUsuario).orElse(null);
        boolean isNew = (perfil == null);
        perfilDto.setImagenPerfil(isNew ? null : perfil.getImagenPerfil());

        if (archivoImagenPerfil != null && !archivoImagenPerfil.isEmpty()) {

            validarImagenPerfil(archivoImagenPerfil);

            String oldImagePath = perfilDto.getImagenPerfil();

            String newImageWebPath = almacenamientoArchivosService.guardarArchivo(archivoImagenPerfil);
            if (newImageWebPath == null || newImageWebPath.isBlank()) {

                throw new ArchivoInvalidoException(
                        "perfilUsuario",
                        "archivoImagenPerfil",
                        archivoImagenPerfil.getOriginalFilename(),
                        "No se pudo guardar la imagen de perfil."
                );
            }

            perfilDto.setImagenPerfil(newImageWebPath);

            if (oldImagePath != null && !oldImagePath.isBlank()) {
                almacenamientoArchivosService.eliminarArchivo(oldImagePath);
            }
        }

        if (isNew) {
            perfil = PerfilUsuarioMapper.toNuevaEntidad(perfilDto, usuario);
        } else {
            PerfilUsuarioMapper.copiarEnEntidad(perfilDto, perfil);
        }

        perfilUsuarioDAO.save(perfil);
    }

    private void validarImagenPerfil(MultipartFile file) {
        String contentType = file.getContentType();

        if (contentType == null || !java.util.Set.of("image/jpeg", "image/png", "image/gif", "image/webp").contains(contentType)) {
            throw new ArchivoInvalidoException(
                    "perfilUsuario",
                    "archivoImagenPerfil",
                    contentType,
                    "Tipo de archivo no permitido"
            );
        }

        if (file.getSize() > TAMANO_MAXIMO_IMAGEN) {
            throw new ArchivoInvalidoException(
                    "perfilUsuario",
                    "archivoImagenPerfil",
                    file.getSize(),
                    "Archivo demasiado grande (máximo " + TAMANO_MAXIMO_IMAGEN + " bytes)"
            );
        }
    }
}
