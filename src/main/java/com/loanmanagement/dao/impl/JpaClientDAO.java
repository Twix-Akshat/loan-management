package com.loanmanagement.dao.impl;

import com.loanmanagement.config.JpaUtil;
import com.loanmanagement.dao.ClientDAO;
import com.loanmanagement.model.Client;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class JpaClientDAO implements ClientDAO {

    @Override
    public Client save(Client client) {
        return inTransaction(em -> {
            em.persist(client);
            return client;
        });
    }

    @Override
    public Optional<Client> findById(Long id) {
        return read(em -> Optional.ofNullable(em.find(Client.class, id)));
    }

    @Override
    public List<Client> findAll() {
        return read(em -> em.createQuery(
                "SELECT c FROM Client c ORDER BY c.lastName, c.firstName",
                Client.class).getResultList());
    }

    @Override
    public Optional<Client> findByEmail(String email) {
        return read(em -> em.createQuery(
                "SELECT c FROM Client c WHERE c.email = :email", Client.class)
                .setParameter("email", email)
                .setMaxResults(1)
                .getResultStream()
                .findFirst());
    }

    @Override
    public Client update(Client client) {
        return inTransaction(em -> em.merge(client));
    }

    @Override
    public void deleteById(Long id) {
        inTransaction(em -> {
            Client found = em.find(Client.class, id);
            if (found != null) {
                em.remove(found);
            }
            return null;
        });
    }

    private <T> T inTransaction(Function<EntityManager, T> work) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            em.getTransaction().begin();
            T result = work.apply(em);
            em.getTransaction().commit();
            return result;
        } catch (RuntimeException ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw ex;
        } finally {
            em.close();
        }
    }

    private <T> T read(Function<EntityManager, T> work) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return work.apply(em);
        } finally {
            em.close();
        }
    }
}
