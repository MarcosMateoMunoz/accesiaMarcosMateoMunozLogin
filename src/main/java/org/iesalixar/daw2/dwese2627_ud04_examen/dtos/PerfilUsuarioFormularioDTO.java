package org.iesalixar.daw2.dwese2627_ud04_examen.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PerfilUsuarioFormularioDTO {

    private Long idUsuario;

    private String correo;

    @NotBlank(message = "{msg.perfilUsuario.nombre.notblank}")
    @Size(max = 100, message = "{msg.perfilUsuario.nombre.size}")
    private String nombre;

    @NotBlank(message = "{msg.perfilUsuario.apellidos.notblank}")
    @Size(max = 100, message = "{msg.perfilUsuario.apellidos.size}")
    private String apellidos;

    @Size(max = 30, message = "{msg.perfilUsuario.telefono.size}")
    private String telefono;

    @Size(max = 255, message = "{msg.perfilUsuario.imagenPerfil.size}")
    private String imagenPerfil;

    @Size(max = 500, message = "{msg.perfilUsuario.biografia.size}")
    private String biografia;

    @Size(max = 10, message = "{msg.perfilUsuario.idioma.size}")
    private String idioma;
}
