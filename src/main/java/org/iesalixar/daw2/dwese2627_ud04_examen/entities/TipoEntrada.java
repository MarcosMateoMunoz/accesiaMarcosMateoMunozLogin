package org.iesalixar.daw2.dwese2627_ud04_examen.entities;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tipos_entrada", uniqueConstraints = @UniqueConstraint(columnNames = {"id_establecimiento", "numero"}))
public class TipoEntrada {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer numero;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(name = "precio_referencia", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioReferencia;

    @Column
    private Integer cupo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_establecimiento", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Establecimiento establecimiento;
}
