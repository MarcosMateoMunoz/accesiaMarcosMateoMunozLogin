package org.iesalixar.daw2.dwese2627_ud04_examen.daos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.TipoEntrada;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

@Repository
@Transactional

public class TipoEntradaDAOImpl implements TipoEntradaDAO {

    private static final Logger logger = LoggerFactory.getLogger(TipoEntradaDAOImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<TipoEntrada> listarTodosTiposEntrada() {
        logger.info("Listing all tiposEntrada with their establecimientos from the database.");
        String hql = "SELECT p FROM TipoEntrada p LEFT JOIN FETCH p.establecimiento";
        List<TipoEntrada> tiposEntrada = entityManager.createQuery(hql, TipoEntrada.class).getResultList();
        logger.info("Retrieved {} tiposEntrada from the database.", tiposEntrada.size());
        return tiposEntrada;
    }

    @Override
    public Page<TipoEntrada> findAll(Pageable pageable, String correo) {
        logger.info("Listing tiposEntrada with pagination and sorting: {}", pageable);

        String hql = "SELECT p FROM TipoEntrada p LEFT JOIN FETCH p.establecimiento r WHERE UPPER(p.establecimiento.usuario.correo) = UPPER(:correo)";

        List<String> orders = new ArrayList<>();

        for (Sort.Order order : pageable.getSort()) {

            String property = switch (order.getProperty()) {
                case "id" -> "p.id";
                case "numero" -> "p.numero";
                case "nombre" -> "p.nombre";
                case "establecimiento.nombre" -> "r.nombre";
                default -> throw new IllegalArgumentException(
                        "Invalid sorting property: " + order.getProperty());
            };

            orders.add(property + (order.isAscending() ? " ASC" : " DESC"));
        }

        if (pageable.getSort().getOrderFor("id") == null) {
            orders.add("p.id ASC");
        }

        hql += " ORDER BY " + String.join(", ", orders);

        TypedQuery<TipoEntrada> query = entityManager.createQuery(hql, TipoEntrada.class).setParameter("correo", correo);

        if (pageable.isPaged()) {
            query.setFirstResult(Math.toIntExact(pageable.getOffset()));
            query.setMaxResults(pageable.getPageSize());
        }

        List<TipoEntrada> tiposEntrada = query.getResultList();

        String countHql = "SELECT COUNT(p) FROM TipoEntrada p WHERE UPPER(p.establecimiento.usuario.correo) = UPPER(:correo)";
        Long total = entityManager.createQuery(countHql, Long.class).setParameter("correo", correo).getSingleResult();

        logger.info("Retrieved {} tiposEntrada from a total of {}.", tiposEntrada.size(), total);

        return new PageImpl<>(tiposEntrada, pageable, total);
    }

    @Override
    public void insertarTipoEntrada(TipoEntrada tipoEntrada) {
        logger.info("Inserting tipoEntrada with numero: {}, nombre: {}, idEstablecimiento: {}",
                tipoEntrada.getNumero(),
                tipoEntrada.getNombre(),
                tipoEntrada.getEstablecimiento() != null ? tipoEntrada.getEstablecimiento().getId() : null
        );
        entityManager.persist(tipoEntrada);
        logger.info("Inserted tipoEntrada with ID: {}", tipoEntrada.getId());
    }

    @Override
    public void actualizarTipoEntrada(TipoEntrada tipoEntrada) {
        logger.info("Updating tipoEntrada with id: {}", tipoEntrada.getId());
        entityManager.merge(tipoEntrada);
        logger.info("Updated tipoEntrada with id: {}", tipoEntrada.getId());
    }

    @Override
    public void eliminarTipoEntrada(Long id) {
        logger.info("Deleting tipoEntrada with id: {}", id);
        TipoEntrada tipoEntrada = entityManager.find(TipoEntrada.class, id);
        if (tipoEntrada != null) {
            entityManager.remove(tipoEntrada);
            logger.info("Deleted tipoEntrada with id: {}", id);
        } else {
            logger.warn("TipoEntrada with id: {} not found.", id);
        }
    }

    @Override
    public Optional<TipoEntrada> obtenerTipoEntradaPorId(Long id) {
        logger.info("Retrieving tipoEntrada by id: {}", id);

        String hql = "SELECT p FROM TipoEntrada p LEFT JOIN FETCH p.establecimiento WHERE p.id = :id";

        List<TipoEntrada> tiposEntrada = entityManager.createQuery(hql, TipoEntrada.class)
                .setParameter("id", id)
                .getResultList();

        Optional<TipoEntrada> tipoEntrada = tiposEntrada.stream().findFirst();

        if (tipoEntrada.isPresent()) {
            logger.info("TipoEntrada retrieved: {} - {}",
                    tipoEntrada.get().getNumero(),
                    tipoEntrada.get().getNombre());
        } else {
            logger.warn("No tipoEntrada found with id: {}", id);
        }

        return tipoEntrada;
    }

    @Override
    public boolean existeTipoEntradaPorNumero(Integer numero, Long idEstablecimiento) {
        logger.info("Checking if tipoEntrada with numero: {} exists", numero);
        String hql = "SELECT COUNT(p) FROM TipoEntrada p WHERE p.numero = :numero AND p.establecimiento.id = :idEstablecimiento";
        Long count = entityManager.createQuery(hql, Long.class)
                .setParameter("numero", numero)
                .setParameter("idEstablecimiento", idEstablecimiento)
                .getSingleResult();

        boolean exists = count != null && count > 0;

        logger.info("TipoEntrada with numero: {} exists: {}", numero, exists);

        return exists;
    }

    @Override
    public boolean existeTipoEntradaPorNumeroYNoId(Integer numero, Long idEstablecimiento, Long id) {
        logger.info("Checking if tipoEntrada with numero: {} exists excluding id: {}", numero, id);
        String hql = "SELECT COUNT(p) FROM TipoEntrada p WHERE p.numero = :numero AND p.establecimiento.id = :idEstablecimiento AND p.id != :id";
        Long count = entityManager.createQuery(hql, Long.class)
                .setParameter("numero", numero)
                .setParameter("idEstablecimiento", idEstablecimiento)
                .setParameter("id", id)
                .getSingleResult();

        boolean exists = count != null && count > 0;

        logger.info("TipoEntrada with numero: {} exists excluding id {}: {}", numero, id, exists);

        return exists;
    }
}
