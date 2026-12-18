package org.iesalixar.daw2.dwese2627_ud04_examen.daos;

import org.iesalixar.daw2.dwese2627_ud04_examen.entities.PerfilUsuario;

import java.util.Optional;

public interface PerfilUsuarioDAO {

    Optional<PerfilUsuario> buscarPorIdUsuario(Long idUsuario);
    void save(PerfilUsuario perfil);
    boolean existePerfilUsuarioPorIdUsuario(Long idUsuario);

}
