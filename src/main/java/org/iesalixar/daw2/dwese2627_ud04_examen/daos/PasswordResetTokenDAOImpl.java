package org.iesalixar.daw2.dwese2627_ud04_examen.daos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.PasswordResetToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Implementación de {@link PasswordResetTokenDAO} con JPA/Hibernate.
 *
 * {@code @Repository}: componente de persistencia que Spring crea e inyecta en los services.
 * {@code @Transactional}: cada método se ejecuta en una transacción (o se une a la del service).
 */
@Repository
@Transactional
public class PasswordResetTokenDAOImpl implements PasswordResetTokenDAO {

    // Logger para registrar eventos en esta clase
    private static final Logger logger = LoggerFactory.getLogger(PasswordResetTokenDAOImpl.class);

    // Spring inyecta el EntityManager de Hibernate para trabajar con la BD
    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Busca el token por su hash con el usuario cargado (JOIN FETCH).
     *
     * @param tokenHash hash SHA-256 del token.
     * @return el token, o {@code null} si no existe.
     */
    @Override
    public PasswordResetToken getTokenByHash(String tokenHash) {
        String hql = "SELECT t FROM PasswordResetToken t JOIN FETCH t.user WHERE t.tokenHash = :hash";
        List<PasswordResetToken> result = entityManager.createQuery(hql, PasswordResetToken.class)
                .setParameter("hash", tokenHash)
                .setLockMode(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
                .getResultList();
        return result.isEmpty() ? null : result.get(0);
    }

    /**
     * Guarda un token nuevo con {@code persist}.
     *
     * @param token token a guardar.
     */
    @Override
    public void insertToken(PasswordResetToken token) {
        logger.info("Guardando token de reseteo para el usuario {}", token.getUser().getId());
        entityManager.persist(token);
    }

    /**
     * Actualiza un token con {@code merge}.
     *
     * @param token token a actualizar.
     */
    @Override
    public void updateToken(PasswordResetToken token) {
        entityManager.merge(token);
    }

    /**
     * Marca como usados los tokens activos del usuario con un UPDATE en HQL.
     *
     * @param userId id del usuario.
     * @param now    fecha y hora de invalidación.
     * @return número de filas actualizadas.
     */
    @Override
    public int invalidateAllActiveTokensForUser(Long userId, LocalDateTime now) {
        String hql = "UPDATE PasswordResetToken t SET t.usedAt = :now WHERE t.user.id = :userId AND t.usedAt IS NULL";
        return entityManager.createQuery(hql)
                .setParameter("now", now)
                .setParameter("userId", userId)
                .executeUpdate();
    }
}
