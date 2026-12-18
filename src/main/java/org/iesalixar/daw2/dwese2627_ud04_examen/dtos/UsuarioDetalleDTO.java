package org.iesalixar.daw2.dwese2627_ud04_examen.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioDetalleDTO {

    private Long id;

    private String correo;

    private String hashContrasena;

    private Boolean activo;

    private Boolean cuentaNoBloqueada;

    private LocalDateTime ultimoCambioContrasena;

    private LocalDateTime fechaCaducidadContrasena;

    private Integer intentosFallidos;

    private Boolean correoVerificado;

    private Boolean debeCambiarContrasena;

    private String nombre;

    private String apellidos;

    private String telefono;

    private String imagenPerfil;

    private String biografia;

    private String idioma;

    private Set<String> roles;
}
