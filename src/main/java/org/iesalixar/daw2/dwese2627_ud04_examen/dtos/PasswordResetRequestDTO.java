package org.iesalixar.daw2.dwese2627_ud04_examen.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** Formulario "¿Olvidaste tu contraseña?": solo el email. */
@Data
public class PasswordResetRequestDTO {

    /**
     * Email de la cuenta cuya contraseña se quiere restablecer.
     */
    @NotBlank(message = "{msg.user.email.notBlank}")
    @Email(message = "{msg.user.email.invalid}")
    private String email;
}
