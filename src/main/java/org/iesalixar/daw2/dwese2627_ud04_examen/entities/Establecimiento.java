package org.iesalixar.daw2.dwese2627_ud04_examen.entities;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "establecimientos", uniqueConstraints = @UniqueConstraint(columnNames = {"nombre", "direccion"}))
public class Establecimiento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String direccion;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(name = "aforo_maximo", nullable = false)
    private Integer aforoMaximo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Usuario usuario;

    @OneToMany(mappedBy = "establecimiento", fetch = FetchType.LAZY,
            cascade = CascadeType.ALL, orphanRemoval = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<TipoEntrada> tiposEntrada = new ArrayList<>();
}
