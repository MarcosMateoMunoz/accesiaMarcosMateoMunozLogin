package org.iesalixar.daw2.dwese2627_ud04_examen.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Digits;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TipoEntradaActualizarDTO {

    @NotNull(message = "{msg.tipoEntrada.id.notEmpty}")
    private Long id;

    @NotNull(message = "{msg.tipoEntrada.numero.notEmpty}")
    @Positive(message = "{msg.tipoEntrada.numero.notEmpty}")
    private Integer numero;

    @NotBlank(message = "{msg.tipoEntrada.nombre.notEmpty}")
    @Size(max = 100, message = "{msg.tipoEntrada.nombre.size}")
    private String nombre;
    @NotNull(message = "{msg.tipoEntrada.precioReferencia.required}")
    @PositiveOrZero(message = "{msg.tipoEntrada.precioReferencia.required}")
    @Digits(integer = 8, fraction = 2, message = "{msg.tipoEntrada.precioReferencia.required}")
    private BigDecimal precioReferencia;
    @Positive(message = "{msg.tipoEntrada.cupo.positive}")
    private Integer cupo;

    @NotNull(message = "{msg.tipoEntrada.idEstablecimiento.notNull}")
    private Long idEstablecimiento;
}
