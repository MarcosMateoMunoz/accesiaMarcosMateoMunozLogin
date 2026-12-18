package org.iesalixar.daw2.dwese2627_ud04_examen.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Token de un solo uso para restablecer la contraseña (tabla 'password_reset_tokens').
 * En la BD se guarda el hash SHA-256 del token, nunca el token en claro.
 */
@Entity
@Table(name = "password_reset_tokens")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PasswordResetToken {

    /**
     * Clave primaria autoincremental.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Usuario dueño del token (un usuario puede pedir varios a lo largo del tiempo) */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Usuario user;

    /** SHA-256 en hexadecimal */
    @Column(name = "token_hash", nullable = false, length = 64)
    private String tokenHash;

    /**
     * Fecha y hora en la que caduca (creación + 45 minutos).
     */
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    /** Si no es null, el token ya se ha usado */
    @Column(name = "used_at")
    private LocalDateTime usedAt;

    /**
     * Fecha y hora de creación.
     */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /**
     * IP desde la que se pidió (auditoría).
     */
    @Column(name = "request_ip", length = 45)
    private String requestIp;

    /**
     * Navegador desde el que se pidió (auditoría).
     */
    @Column(name = "user_agent", length = 255)
    private String userAgent;

    /**
     * Indica si el token ha caducado.
     *
     * @return {@code true} si la fecha de caducidad ya ha pasado.
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    /**
     * Indica si el token ya se ha usado.
     *
     * @return {@code true} si tiene fecha de uso.
     */
    public boolean isUsed() {
        return usedAt != null;
    }
}
