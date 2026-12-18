package org.iesalixar.daw2.dwese2627_ud04_examen.daos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Rol;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

@Repository
@Transactional

public class RolDAOImpl implements RolDAO {

    private static final Logger logger = LoggerFactory.getLogger(RolDAOImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Rol> listarTodosRoles() {
        logger.info("Listing all roles from the database.");

        String hql = "SELECT r FROM Rol r";

        List<Rol> roles = entityManager.createQuery(hql, Rol.class)
                .getResultList();

        logger.info("Retrieved {} roles from the database.", roles.size());

        return roles;
    }

    @Override
    public List<Rol> buscarPorIds(Collection<Long> ids) {
        logger.info("Retrieving roles with IDs: {}", ids);

        if (ids == null || ids.isEmpty()) {
            logger.warn("No rol IDs provided.");
            return List.of();
        }

        String hql = "SELECT r FROM Rol r WHERE r.id IN :ids";

        List<Rol> roles = entityManager.createQuery(hql, Rol.class)
                .setParameter("ids", ids)
                .getResultList();

        logger.info("Retrieved {} roles from the database.", roles.size());

        return roles;
    }
}
