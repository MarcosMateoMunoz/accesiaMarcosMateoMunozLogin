package org.iesalixar.daw2.dwese2627_ud04_examen.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EstablecimientoCrearDTO {

    private Long id;

    @NotBlank(message = "{msg.establecimiento.direccion.notEmpty}")
    @Size(max = 200, message = "{msg.establecimiento.direccion.size}")
    private String direccion;

    @NotBlank(message = "{msg.establecimiento.nombre.notEmpty}")
    @Size(max = 100, message = "{msg.establecimiento.nombre.size}")
    private String nombre;
    @NotNull(message = "{msg.establecimiento.aforoMaximo.required}")
    @Positive(message = "{msg.establecimiento.aforoMaximo.required}")
    private Integer aforoMaximo;
}
