package org.iesalixar.daw2.dwese2627_ud04_examen.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstablecimientoDetalleDTO {
    private Long id;
    private String direccion;
    private String nombre;
    private Integer aforoMaximo;
    private List<TipoEntradaDTO> tiposEntrada;
}
