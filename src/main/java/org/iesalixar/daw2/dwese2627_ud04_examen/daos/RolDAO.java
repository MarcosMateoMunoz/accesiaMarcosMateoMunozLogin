package org.iesalixar.daw2.dwese2627_ud04_examen.daos;

import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Rol;

import java.util.Collection;
import java.util.List;

public interface RolDAO {

    List<Rol> listarTodosRoles();
    List<Rol> buscarPorIds(Collection<Long> ids);

}
