package org.iesalixar.daw2.dwese2627_ud04_examen.services;

/**
 * Casos de uso del restablecimiento de contraseña por correo.
 */
public interface PasswordResetService {
    /**
     * Pide el restablecimiento: si el email existe, envía un enlace con un token.
     *
     * @param email     email del usuario.
     * @param requestIp IP de la petición.
     * @param userAgent navegador de la petición.
     */
    void requestPasswordReset(String email, String requestIp, String userAgent);
    /**
     * Cambia la contraseña usando el token del enlace.
     *
     * @param rawToken    token recibido por correo.
     * @param newPassword contraseña nueva.
     * @throws IllegalArgumentException si el token no es válido.
     */
    void resetPassword(String rawToken, String newPassword);
}
