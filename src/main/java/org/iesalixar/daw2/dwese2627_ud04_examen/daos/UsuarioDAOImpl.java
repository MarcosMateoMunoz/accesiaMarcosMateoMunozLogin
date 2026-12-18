package org.iesalixar.daw2.dwese2627_ud04_examen.daos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Usuario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

@Repository
@Transactional

public class UsuarioDAOImpl implements UsuarioDAO {

    private static final Logger logger = LoggerFactory.getLogger(UsuarioDAOImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Usuario> listarTodosUsuarios() {
        logger.info("Listing all usuarios from the database.");
        String hql = "SELECT u FROM Usuario u";
        List<Usuario> usuarios = entityManager.createQuery(hql, Usuario.class).getResultList();
        logger.info("Retrieved {} usuarios from the database.", usuarios.size());
        return usuarios;
    }

    @Override
    public Page<Usuario> findAll(Pageable pageable) {
        logger.info("Listing usuarios with pagination and sorting: {}", pageable);

        String hql = "SELECT u FROM Usuario u";

        List<String> orders = new ArrayList<>();

        for (Sort.Order order : pageable.getSort()) {

            String property = switch (order.getProperty()) {
                case "id" -> "u.id";
                case "correo" -> "u.correo";
                case "hashContrasena" -> "u.hashContrasena";
                case "activo" -> "u.activo";
                case "cuentaNoBloqueada" -> "u.cuentaNoBloqueada";
                case "ultimoCambioContrasena" -> "u.ultimoCambioContrasena";
                case "fechaCaducidadContrasena" -> "u.fechaCaducidadContrasena";
                case "intentosFallidos" -> "u.intentosFallidos";
                case "correoVerificado" -> "u.correoVerificado";
                case "debeCambiarContrasena" -> "u.debeCambiarContrasena";
                default -> throw new IllegalArgumentException(
                        "Invalid sorting property: " + order.getProperty());
            };

            orders.add(property + (order.isAscending() ? " ASC" : " DESC"));
        }

        if (pageable.getSort().getOrderFor("id") == null) {
            orders.add("u.id ASC");
        }

        hql += " ORDER BY " + String.join(", ", orders);

        logger.info("Executing HQL query: {}", hql);

        TypedQuery<Usuario> query = entityManager.createQuery(hql, Usuario.class);

        if (pageable.isPaged()) {
            query.setFirstResult(Math.toIntExact(pageable.getOffset()));
            query.setMaxResults(pageable.getPageSize());
        }

        List<Usuario> usuarios = query.getResultList();

        String countHql = "SELECT COUNT(u) FROM Usuario u";

        Long total = entityManager.createQuery(countHql, Long.class)
                .getSingleResult();

        logger.info("Retrieved {} usuarios from a total of {}.", usuarios.size(), total);

        return new PageImpl<>(usuarios, pageable, total);
    }

    @Override
    public void insertarUsuario(Usuario usuario) {
        logger.info("Inserting usuario with correo: {}", usuario.getCorreo());
        entityManager.persist(usuario);
        logger.info("Inserted usuario with ID: {}", usuario.getId());
    }

    @Override
    public void actualizarUsuario(Usuario usuario) {
        logger.info("Updating usuario with id: {}", usuario.getId());
        entityManager.merge(usuario);
        logger.info("Updated usuario with id: {}", usuario.getId());
    }

    @Override
    public void eliminarUsuario(Long id) {
        logger.info("Deleting usuario with id: {}", id);
        Usuario usuario = entityManager.find(Usuario.class, id);

        if (usuario != null) {
            entityManager.remove(usuario);
            logger.info("Deleted usuario with id: {}", id);
        } else {
            logger.warn("Usuario with id: {} not found.", id);
        }
    }

    @Override
    public Optional<Usuario> obtenerUsuarioPorId(Long id) {
        logger.info("Retrieving usuario by id: {}", id);
        Usuario usuario = entityManager.find(Usuario.class, id);

        if (usuario != null) {
            logger.info("Usuario retrieved: {} - {}", usuario.getId(), usuario.getCorreo());
        } else {
            logger.warn("No usuario found with id: {}", id);
        }

        return Optional.ofNullable(usuario);
    }

    @Override
    public boolean existeUsuarioPorNombreUsuario(String nombreUsuario) {
        logger.info("Checking if usuario with nombreUsuario: {} exists", nombreUsuario);

        String hql = "SELECT COUNT(u) FROM Usuario u WHERE UPPER(u.correo) = UPPER(:nombreUsuario)";

        Long count = entityManager.createQuery(hql, Long.class)
                .setParameter("nombreUsuario", nombreUsuario)
                .getSingleResult();

        boolean exists = count != null && count > 0;

        logger.info("Usuario with nombreUsuario: {} exists: {}", nombreUsuario, exists);

        return exists;
    }

    @Override
    public boolean existeUsuarioPorNombreUsuarioYNoId(String nombreUsuario, Long id) {
        logger.info("Checking if usuario with nombreUsuario: {} exists excluding id: {}", nombreUsuario, id);

        String hql = "SELECT COUNT(u) FROM Usuario u WHERE UPPER(u.correo) = UPPER(:nombreUsuario) AND u.id != :id";

        Long count = entityManager.createQuery(hql, Long.class)
                .setParameter("nombreUsuario", nombreUsuario)
                .setParameter("id", id)
                .getSingleResult();

        boolean exists = count != null && count > 0;

        logger.info("Usuario with nombreUsuario: {} exists excluding id {}: {}", nombreUsuario, id, exists);

        return exists;
    }

    @Override
    public Optional<Usuario> buscarPorCorreo(String correo) {
        logger.info("Retrieving usuario by correo.");

        String hql = "SELECT DISTINCT u FROM Usuario u LEFT JOIN FETCH u.roles WHERE UPPER(u.correo) = UPPER(:correo)";

        List<Usuario> usuarios = entityManager.createQuery(hql, Usuario.class)
                .setParameter("correo", correo)
                .getResultList();

        Optional<Usuario> usuario = usuarios.stream().findFirst();

        if (usuario.isPresent()) {
            logger.info("Usuario retrieved with id: {}", usuario.get().getId());
        } else {
            logger.warn("No usuario found with the specified correo.");
        }

        return usuario;
    }
}
