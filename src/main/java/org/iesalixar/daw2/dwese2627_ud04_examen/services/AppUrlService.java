package org.iesalixar.daw2.dwese2627_ud04_examen.services;

/**
 * Construye las URLs absolutas de la aplicación que se envían fuera (por ejemplo, por correo).
 */
public interface AppUrlService {
    /**
     * URL absoluta del formulario de reseteo con el token, para ponerla en el correo.
     *
     * @param rawToken token sin cifrar (el que viaja en el enlace).
     * @return la URL completa, por ejemplo {@code http://localhost:8080/auth/reset-password?token=...}.
     */
    String buildResetUrl(String rawToken);
}
