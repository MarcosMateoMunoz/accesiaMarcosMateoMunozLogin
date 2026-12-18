package org.iesalixar.daw2.dwese2627_ud04_examen.dtos;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioActualizarDTO {

    @NotNull(message = "{msg.usuario.id.notnull}")
    private Long id;

    @Email(message = "{msg.usuario.correo.invalid}")
    @NotBlank(message = "{msg.usuario.nombreUsuario.notblank}")
    @Size(min = 4, max = 100, message = "{msg.usuario.nombreUsuario.size}")
    private String correo;

    @Pattern(regexp = "^$|^.{8,72}$", message = "{msg.usuario.hashContrasena.size}")
    private String hashContrasena;

    @NotNull(message = "{msg.usuario.activo.notnull}")
    private Boolean activo;

    @NotNull(message = "{msg.usuario.cuentaNoBloqueada.notnull}")
    private Boolean cuentaNoBloqueada;

    @PastOrPresent(message = "{msg.usuario.ultimoCambioContrasena.pastorpresent}")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime ultimoCambioContrasena;

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime fechaCaducidadContrasena;

    @Min(value = 0, message = "{msg.usuario.intentosFallidos.min}")
    private Integer intentosFallidos;

    @NotNull(message = "{msg.usuario.correoVerificado.notnull}")
    private Boolean correoVerificado;

    @NotNull(message = "{msg.usuario.debeCambiarContrasena.notnull}")
    private Boolean debeCambiarContrasena;

    @NotEmpty(message = "{msg.usuario.roles.notempty}")
    private Set<Long> idsRoles = new HashSet<>();
}
