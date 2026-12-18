package org.iesalixar.daw2.dwese2627_ud04_examen.daos;

import org.iesalixar.daw2.dwese2627_ud04_examen.entities.TipoEntrada;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface TipoEntradaDAO {

    List<TipoEntrada> listarTodosTiposEntrada();
    Page<TipoEntrada> findAll(Pageable pageable, String correo);

    void insertarTipoEntrada(TipoEntrada tipoEntrada);
    void actualizarTipoEntrada(TipoEntrada tipoEntrada);
    void eliminarTipoEntrada(Long id);
    Optional<TipoEntrada> obtenerTipoEntradaPorId(Long id);

    boolean existeTipoEntradaPorNumero(Integer numero, Long idEstablecimiento);
    boolean existeTipoEntradaPorNumeroYNoId(Integer numero, Long idEstablecimiento, Long id);
}
