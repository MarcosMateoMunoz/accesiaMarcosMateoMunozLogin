package org.iesalixar.daw2.dwese2627_ud04_examen.daos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Establecimiento;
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

public class EstablecimientoDAOImpl implements EstablecimientoDAO {

    private static final Logger logger = LoggerFactory.getLogger(EstablecimientoDAOImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Establecimiento> listarTodosEstablecimientos() {
        logger.info("Listing all establecimientos from the database.");
        String hql = "SELECT r FROM Establecimiento r";
        List<Establecimiento> establecimientos = entityManager.createQuery(hql, Establecimiento.class).getResultList();
        logger.info("Retrieved {} establecimientos from the database.", establecimientos.size());
        return establecimientos;
    }

    @Override
    public Page<Establecimiento> findAll(Pageable pageable, String correo) {
        logger.info("Listing establecimientos with pagination and sorting: {}", pageable);

        String hql = "SELECT r FROM Establecimiento r WHERE UPPER(r.usuario.correo) = UPPER(:correo)";

        List<String> orders = new ArrayList<>();

        for (Sort.Order order : pageable.getSort()) {

            String property = switch (order.getProperty()) {
                case "id" -> "r.id";
                case "direccion" -> "r.direccion";
                case "nombre" -> "r.nombre";
                default -> throw new IllegalArgumentException(
                        "Invalid sorting property: " + order.getProperty());
            };

            orders.add(property + (order.isAscending() ? " ASC" : " DESC"));
        }

        if (pageable.getSort().getOrderFor("id") == null) {
            orders.add("r.id ASC");
        }

        hql += " ORDER BY " + String.join(", ", orders);

        TypedQuery<Establecimiento> query = entityManager.createQuery(hql, Establecimiento.class).setParameter("correo", correo);

        if (pageable.isPaged()) {
            query.setFirstResult(Math.toIntExact(pageable.getOffset()));
            query.setMaxResults(pageable.getPageSize());
        }

        List<Establecimiento> establecimientos = query.getResultList();

        String countHql = "SELECT COUNT(r) FROM Establecimiento r WHERE UPPER(r.usuario.correo) = UPPER(:correo)";
        Long total = entityManager.createQuery(countHql, Long.class).setParameter("correo", correo).getSingleResult();

        logger.info("Retrieved {} establecimientos from a total of {}.", establecimientos.size(), total);

        return new PageImpl<>(establecimientos, pageable, total);
    }

    @Override
    public void insertarEstablecimiento(Establecimiento establecimiento) {
        logger.info("Inserting establecimiento with direccion: {} and nombre: {}", establecimiento.getDireccion(), establecimiento.getNombre());
        entityManager.persist(establecimiento);
        logger.info("Inserted establecimiento with ID: {}", establecimiento.getId());
    }

    @Override
    public void actualizarEstablecimiento(Establecimiento establecimiento) {
        logger.info("Updating establecimiento with id: {}", establecimiento.getId());
        entityManager.merge(establecimiento);
        logger.info("Updated establecimiento with id: {}", establecimiento.getId());
    }

    @Override
    public void eliminarEstablecimiento(Long id) {
        logger.info("Deleting establecimiento with id: {}", id);
        Establecimiento establecimiento = entityManager.find(Establecimiento.class, id);
        if (establecimiento != null) {
            entityManager.remove(establecimiento);
            logger.info("Deleted establecimiento with id: {}", id);
        } else {
            logger.warn("Establecimiento with id: {} not found.", id);
        }
    }

    @Override
    public Optional<Establecimiento> obtenerEstablecimientoPorId(Long id) {
        logger.info("Retrieving establecimiento by id: {}", id);
        Establecimiento establecimiento = entityManager.find(Establecimiento.class, id);

        if (establecimiento != null) {
            logger.info("Establecimiento retrieved: {} - {}", establecimiento.getDireccion(), establecimiento.getNombre());
        } else {
            logger.warn("No establecimiento found with id: {}", id);
        }

        return Optional.ofNullable(establecimiento);
    }

    @Override
    public boolean existeEstablecimientoPorDireccion(String direccion, String nombre) {
        String hql = "SELECT COUNT(r) FROM Establecimiento r WHERE UPPER(r.direccion) = :direccion AND UPPER(r.nombre) = UPPER(:nombre)";
        Long count = entityManager.createQuery(hql, Long.class)
                .setParameter("direccion", direccion.toUpperCase())
                .setParameter("nombre", nombre)
                .getSingleResult();
        boolean exists = count != null && count > 0;
        logger.info("Establecimiento with direccion: {} exists: {}", direccion, exists);
        return exists;
    }

    @Override
    public boolean existeEstablecimientoPorDireccionYNoId(String direccion, String nombre, Long id) {
        logger.info("Checking if establecimiento with direccion: {} exists excluding id: {}", direccion, id);
        String hql = "SELECT COUNT(r) FROM Establecimiento r WHERE UPPER(r.direccion) = :direccion AND UPPER(r.nombre) = UPPER(:nombre) AND r.id != :id";
        Long count = entityManager.createQuery(hql, Long.class)
                .setParameter("direccion", direccion.toUpperCase())
                .setParameter("nombre", nombre)
                .setParameter("id", id)
                .getSingleResult();
        boolean exists = count != null && count > 0;
        logger.info("Establecimiento with direccion: {} exists excluding id {}: {}", direccion, id, exists);
        return exists;
    }
    @Override
    public List<Establecimiento> listarPorCorreo(String correo) {
        return entityManager.createQuery("SELECT r FROM Establecimiento r WHERE UPPER(r.usuario.correo) = UPPER(:correo)", Establecimiento.class)
                .setParameter("correo", correo)
                .getResultList();
    }
}
