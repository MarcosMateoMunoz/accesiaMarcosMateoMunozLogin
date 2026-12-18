package org.iesalixar.daw2.dwese2627_ud04_examen.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Formulario de nueva contraseña: token del enlace + contraseña + confirmación. */
@Data
public class PasswordResetDTO {

    /**
     * Token del enlace del correo (viaja en un campo oculto).
     */
    @NotBlank
    private String token;

    /**
     * Contraseña nueva: entre 8 y 72 caracteres (72 es el máximo de BCrypt).
     */
    @NotBlank(message = "{msg.user.password.notBlank}")
    @Size(min = 8, max = 72, message = "{msg.user.password.size}")
    private String newPassword;

    /**
     * Repetición de la contraseña nueva (tiene que coincidir).
     */
    @NotBlank(message = "{msg.user.password.notBlank}")
    private String confirmPassword;
}
