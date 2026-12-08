package com.loanmanagement.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;

public final class JpaUtil {

    private static EntityManagerFactory emf;

    private JpaUtil() { }

    /** Creates the factory lazily; a failed attempt is not cached, so a retry works. */
    public static synchronized EntityManagerFactory getEntityManagerFactory() {
        if (emf == null || !emf.isOpen()) {
            Map<String, Object> props = new HashMap<>();
            props.put("jakarta.persistence.jdbc.user", requiredEnv("DB_USER"));
            props.put("jakarta.persistence.jdbc.password", requiredEnv("DB_PASSWORD"));
            String url = System.getenv("DB_URL");          // optional override
            if (url != null && !url.isBlank()) {
                props.put("jakarta.persistence.jdbc.url", url);
            }
            emf = Persistence.createEntityManagerFactory("loanPU", props);
        }
        return emf;
    }

    public static EntityManager createEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    public static synchronized void shutdown() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
        emf = null;
    }

    private static String requiredEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing environment variable: " + name);
        }
        return value;
    }
}
