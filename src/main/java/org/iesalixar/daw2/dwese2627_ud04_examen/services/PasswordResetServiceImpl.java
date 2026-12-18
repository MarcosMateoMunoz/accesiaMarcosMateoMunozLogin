package org.iesalixar.daw2.dwese2627_ud04_examen.services;

import org.iesalixar.daw2.dwese2627_ud04_examen.daos.PasswordResetTokenDAO;
import org.iesalixar.daw2.dwese2627_ud04_examen.daos.UsuarioDAO;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.PasswordResetToken;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Usuario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Map;

/**
 * Recuperación de contraseña con tokens de un solo uso:
 * se genera un token aleatorio, se guarda su hash, se envía el enlace por correo
 * y al volver con el token se comprueba que existe, no está usado y no ha caducado.
 */
@Service
public class PasswordResetServiceImpl implements PasswordResetService {

    // Logger para registrar eventos en esta clase
    private static final Logger logger = LoggerFactory.getLogger(PasswordResetServiceImpl.class);

    // Parámetros del token y de la caducidad de la contraseña
    private static final int TOKEN_BYTES = 32;            // 256 bits
    private static final int TOKEN_TTL_MINUTES = 45;      // caducidad del enlace
    private static final int PASSWORD_EXPIRY_DAYS = 90;

    // Acceso a la tabla usuarios
    @Autowired
    private UsuarioDAO usuarioDAO;

    // Acceso a la tabla password_reset_tokens
    @Autowired
    private PasswordResetTokenDAO tokenDAO;

    // Cifra la contraseña nueva con BCrypt
    @Autowired
    private PasswordEncoder passwordEncoder;

    // Envía el correo con el enlace
    @Autowired
    private MailService mailService;

    // Construye la URL del enlace
    @Autowired
    private AppUrlService appUrlService;

    /**
     * Genera un token de un solo uso, guarda su hash y envía por correo el enlace para restablecer
     * la contraseña. Si el email no existe no se hace nada (no se revela qué emails están registrados).
     *
     * @param email     email escrito en el formulario.
     * @param requestIp IP desde la que se pide (auditoría).
     * @param userAgent navegador desde el que se pide (auditoría).
     */
    @Override
    @Transactional
    public void requestPasswordReset(String email, String requestIp, String userAgent) {
        Usuario user = usuarioDAO.buscarPorCorreo(email).orElse(null);
        if (user == null) {
            logger.info("Reseteo pedido para un email que no existe");
            return;
        }
        LocalDateTime now = LocalDateTime.now();

        // Solo puede haber un token válido: se invalidan los anteriores
        tokenDAO.invalidateAllActiveTokensForUser(user.getId(), now);

        String rawToken = generateSecureToken();
        PasswordResetToken token = new PasswordResetToken();
        token.setUser(user);
        token.setTokenHash(sha256Hex(rawToken));
        token.setCreatedAt(now);
        token.setExpiresAt(now.plusMinutes(TOKEN_TTL_MINUTES));
        token.setRequestIp(requestIp);
        token.setUserAgent(userAgent != null && userAgent.length() > 255 ? userAgent.substring(0, 255) : userAgent);
        tokenDAO.insertToken(token);

        mailService.sendTemplate(
                user.getCorreo(),
                "mail.passwordreset.subject",
                "mail/password-reset",                       // templates/mail/password-reset.html
                Map.of("resetUrl", appUrlService.buildResetUrl(rawToken), "ttlMinutes", TOKEN_TTL_MINUTES),
                LocaleContextHolder.getLocale());
        logger.info("Enlace de reseteo enviado a {}", user.getCorreo());
    }

    /**
     * Cambia la contraseña del usuario del token y marca el token como usado.
     *
     * @param rawToken    token recibido por correo.
     * @param newPassword contraseña nueva (se guarda cifrada con BCrypt).
     * @throws IllegalArgumentException si el token no existe, ya se usó o ha caducado.
     */
    @Override
    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        PasswordResetToken token = tokenDAO.getTokenByHash(sha256Hex(rawToken));
        if (token == null || token.isUsed() || token.isExpired()) {
            throw new IllegalArgumentException("Token no válido o caducado");
        }
        LocalDateTime now = LocalDateTime.now();

        Usuario user = token.getUser();
        user.setHashContrasena(passwordEncoder.encode(newPassword));
        user.setUltimoCambioContrasena(now);
        user.setFechaCaducidadContrasena(now.plusDays(PASSWORD_EXPIRY_DAYS));
        user.setDebeCambiarContrasena(Boolean.FALSE);
        user.setIntentosFallidos(0);
        user.setCuentaNoBloqueada(Boolean.TRUE);
        usuarioDAO.actualizarUsuario(user);

        token.setUsedAt(now);
        tokenDAO.updateToken(token);
        logger.info("Contraseña restablecida para {}", user.getCorreo());
    }

    /**
     * Genera un token aleatorio seguro apto para URL (Base64 URL-safe sin padding).
     *
     * @return el token sin cifrar.
     */
    private String generateSecureToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * Calcula el hash SHA-256 en hexadecimal (es lo que se guarda y se busca en la BD).
     *
     * @param raw texto a cifrar (el token).
     * @return el hash en hexadecimal.
     */
    private String sha256Hex(String raw) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
