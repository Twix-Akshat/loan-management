package com.loanmanagement;

import com.loanmanagement.config.JpaUtil;
import jakarta.persistence.EntityManager;

/** Test helper: empties the tables, but only ever on a *_test database. */
public final class TestDb {

    private TestDb() { }

    public static void clean() {
        String url = System.getenv("DB_URL");
        if (url == null || !url.endsWith("_test")) {
            throw new IllegalStateException(
                    "Refusing to clean a database that is not a *_test database: " + url);
        }
        EntityManager em = JpaUtil.createEntityManager();
        try {
            em.getTransaction().begin();
            em.createNativeQuery(
                    "TRUNCATE TABLE payments, loans, clients RESTART IDENTITY CASCADE")
                    .executeUpdate();
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }
}
