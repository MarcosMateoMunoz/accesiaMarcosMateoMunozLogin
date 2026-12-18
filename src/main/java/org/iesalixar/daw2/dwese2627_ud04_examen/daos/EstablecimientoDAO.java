package org.iesalixar.daw2.dwese2627_ud04_examen.daos;

import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Establecimiento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface EstablecimientoDAO {

    List<Establecimiento> listarTodosEstablecimientos();
    List<Establecimiento> listarPorCorreo(String correo);
    Page<Establecimiento> findAll(Pageable pageable, String correo);

    void insertarEstablecimiento(Establecimiento establecimiento);
    void actualizarEstablecimiento(Establecimiento establecimiento);
    void eliminarEstablecimiento(Long id);
    Optional<Establecimiento> obtenerEstablecimientoPorId(Long id);

    boolean existeEstablecimientoPorDireccion(String direccion, String nombre);
    boolean existeEstablecimientoPorDireccionYNoId(String direccion, String nombre, Long id);

}
