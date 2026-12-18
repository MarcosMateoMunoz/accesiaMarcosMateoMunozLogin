package org.iesalixar.daw2.dwese2627_ud04_examen.dtos;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TipoEntradaDetalleDTO {
    private Long id;
    private Integer numero;
    private String nombre;
    private BigDecimal precioReferencia;
    private Integer cupo;

    private EstablecimientoDTO establecimiento;
}
