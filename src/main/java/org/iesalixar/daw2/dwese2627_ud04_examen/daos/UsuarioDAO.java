package org.iesalixar.daw2.dwese2627_ud04_examen.daos;

import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface UsuarioDAO {

    List<Usuario> listarTodosUsuarios();
    Page<Usuario> findAll(Pageable pageable);

    void insertarUsuario(Usuario usuario);
    void actualizarUsuario(Usuario usuario);
    void eliminarUsuario(Long id);
    Optional<Usuario> obtenerUsuarioPorId(Long id);
    Optional<Usuario> buscarPorCorreo(String correo);

    boolean existeUsuarioPorNombreUsuario(String nombreUsuario);
    boolean existeUsuarioPorNombreUsuarioYNoId(String nombreUsuario, Long id);

}
