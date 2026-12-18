package org.iesalixar.daw2.dwese2627_ud04_examen.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstablecimientoDTO {
    private Long id;
    private String direccion;
    private String nombre;
    private Integer aforoMaximo;
}
