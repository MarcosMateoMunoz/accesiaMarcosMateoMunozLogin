package org.iesalixar.daw2.dwese2627_ud04_examen.daos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.PerfilUsuario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@Transactional
public class PerfilUsuarioDAOImpl implements PerfilUsuarioDAO {

    private static final Logger logger = LoggerFactory.getLogger(PerfilUsuarioDAOImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public Optional<PerfilUsuario> buscarPorIdUsuario(Long idUsuario) {
        logger.info("Retrieving usuario perfil for usuario with id: {}", idUsuario);

        if (idUsuario == null) {
            logger.warn("Cannot retrieve usuario perfil with null usuario id.");
            return Optional.empty();
        }

        PerfilUsuario perfil = entityManager.find(PerfilUsuario.class, idUsuario);

        if (perfil != null) {
            logger.info("Usuario perfil retrieved for usuario with id: {}", idUsuario);
        } else {
            logger.info("No usuario perfil found for usuario with id: {}", idUsuario);
        }

        return Optional.ofNullable(perfil);
    }

    @Override
    public void save(PerfilUsuario perfil) {

        if (perfil == null) {
            logger.warn("Cannot save a null usuario perfil.");
            return;
        }

        Long idUsuario = perfil.getUsuario().getId();

        logger.info("Saving usuario perfil for usuario with id: {}", idUsuario);

        if (perfil.getId() == null ||
                !existePerfilUsuarioPorIdUsuario(perfil.getId())) {

            logger.info("Inserting new usuario perfil for usuario with id: {}", idUsuario);

            entityManager.persist(perfil);

        } else {

            logger.info("Updating existing usuario perfil for usuario with id: {}", idUsuario);

            entityManager.merge(perfil);
        }

        logger.info("Usuario perfil save operation completed for usuario with id: {}", idUsuario);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existePerfilUsuarioPorIdUsuario(Long idUsuario) {
        logger.info("Checking if usuario perfil exists for usuario with id: {}", idUsuario);

        if (idUsuario == null) {
            logger.warn("Cannot check usuario perfil existence with null usuario id.");
            return false;
        }

        String hql = "SELECT COUNT(up) FROM PerfilUsuario up WHERE up.id = :idUsuario";

        TypedQuery<Long> query = entityManager.createQuery(hql, Long.class);

        query.setParameter("idUsuario", idUsuario);

        Long count = query.getSingleResult();

        boolean exists = count != null && count > 0;

        logger.info("Usuario perfil for usuario with id: {} exists: {}", idUsuario, exists);

        return exists;
    }
}
