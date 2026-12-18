package org.iesalixar.daw2.dwese2627_ud04_examen.services;

import org.iesalixar.daw2.dwese2627_ud04_examen.daos.UsuarioDAO;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Rol;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Usuario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Servicio que usa Spring Security para cargar el usuario de la BD en el login.
 * En esta aplicación el "username" que se escribe en el login es el EMAIL.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    // Logger para registrar eventos en esta clase
    private static final Logger logger = LoggerFactory.getLogger(CustomUserDetailsService.class);

    // Acceso a la tabla usuarios
    @Autowired
    private UsuarioDAO usuarioDAO;

    /**
     * Carga el usuario por su email con sus roles. Spring Security llama a este método en el login
     * y después compara la contraseña escrita con el hash BCrypt.
     *
     * @param username email escrito en el login.
     * @return los datos del usuario para Spring Security (email, hash, roles y si está activo).
     * @throws UsernameNotFoundException si no hay ningún usuario con ese email.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        logger.debug("Cargando usuario {}", username);

        Usuario user = usuarioDAO.buscarPorCorreo(username).orElse(null);
        if (user == null) {
            logger.warn("No existe ningún usuario con email {}", username);
            throw new UsernameNotFoundException("Usuario no encontrado: " + username);
        }

        // org.springframework.security...Usuario (el de Spring), para no confundirlo con nuestra entidad Usuario.
        // OJO: nunca loguear contraseñas ni hashes.
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getCorreo())
                .password(user.getHashContrasena())
                .authorities(user.getRoles().stream().map(Rol::getNombre).toArray(String[]::new)) // ROLE_ADMIN, ROLE_USER
                .accountExpired(false)
                .accountLocked(!Boolean.TRUE.equals(user.getCuentaNoBloqueada()))
                .credentialsExpired(false)
                .disabled(!user.getActivo())
                .build();
    }
}
