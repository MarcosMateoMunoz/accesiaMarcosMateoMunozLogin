package org.iesalixar.daw2.dwese2627_ud04_examen.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
@lombok.ToString(exclude = {"hashContrasena", "perfil", "roles"})
@lombok.EqualsAndHashCode(exclude = {"perfil", "roles", "hashContrasena"})
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "correo", nullable = false, unique = true, length = 100)
    private String correo;

    @Column(name = "hash_contrasena", nullable = false, length = 500)
    private String hashContrasena;

    @Column(name = "activo", nullable = false)
    private Boolean activo = Boolean.TRUE;

    @Column(name = "cuenta_no_bloqueada", nullable = false)
    private Boolean cuentaNoBloqueada = Boolean.TRUE;

    @Column(name = "ultimo_cambio_contrasena")
    private LocalDateTime ultimoCambioContrasena;

    @Column(name = "fecha_caducidad_contrasena")
    private LocalDateTime fechaCaducidadContrasena;

    @Column(name = "intentos_fallidos", nullable = false)
    private Integer intentosFallidos = 0;

    @Column(name = "correo_verificado", nullable = false)
    private Boolean correoVerificado = Boolean.FALSE;

    @Column(name = "debe_cambiar_contrasena", nullable = false)
    private Boolean debeCambiarContrasena = Boolean.FALSE;

    @OneToOne(mappedBy = "usuario", fetch = FetchType.LAZY)
    private PerfilUsuario perfil;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "usuario_roles",
            joinColumns = @JoinColumn(name = "id_usuario", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "id_rol", referencedColumnName = "id")
    )
    private Set<Rol> roles = new HashSet<>();

    public Usuario(String nombreUsuario,
                String hashContrasena,
                Boolean activo,
                Boolean cuentaNoBloqueada,
                LocalDateTime ultimoCambioContrasena,
                LocalDateTime fechaCaducidadContrasena,
                Integer intentosFallidos,
                Boolean correoVerificado,
                Boolean debeCambiarContrasena) {
        this.correo = nombreUsuario;
        this.hashContrasena = hashContrasena;
        this.activo = activo;
        this.cuentaNoBloqueada = cuentaNoBloqueada;
        this.ultimoCambioContrasena = ultimoCambioContrasena;
        this.fechaCaducidadContrasena = fechaCaducidadContrasena;
        this.intentosFallidos = intentosFallidos;
        this.correoVerificado = correoVerificado;
        this.debeCambiarContrasena = debeCambiarContrasena;
    }
}
