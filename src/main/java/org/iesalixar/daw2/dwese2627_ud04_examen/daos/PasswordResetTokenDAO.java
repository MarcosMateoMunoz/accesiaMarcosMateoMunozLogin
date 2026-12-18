package org.iesalixar.daw2.dwese2627_ud04_examen.daos;

import org.iesalixar.daw2.dwese2627_ud04_examen.entities.PasswordResetToken;

import java.time.LocalDateTime;

/**
 * Acceso a la tabla password_reset_tokens (tokens para restablecer la contraseña).
 */
public interface PasswordResetTokenDAO {
    /**
     * Busca un token por su hash SHA-256, con el usuario cargado.
     *
     * @param tokenHash hash del token recibido por correo.
     * @return el token, o {@code null} si no existe.
     */
    PasswordResetToken getTokenByHash(String tokenHash);
    /**
     * Guarda un token nuevo.
     *
     * @param token token a guardar.
     */
    void insertToken(PasswordResetToken token);
    /**
     * Actualiza un token (por ejemplo, para marcarlo como usado).
     *
     * @param token token a actualizar.
     */
    void updateToken(PasswordResetToken token);
    /**
     * Marca como usados todos los tokens activos del usuario, para que solo valga el último.
     *
     * @param userId id del usuario.
     * @param now    fecha y hora que se guarda como "usado".
     * @return número de tokens invalidados.
     */
    int invalidateAllActiveTokensForUser(Long userId, LocalDateTime now);
}
