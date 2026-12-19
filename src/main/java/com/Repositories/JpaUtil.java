package com.Repositories;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JpaUtil {

    private static final String PERSISTENCE_UNIT = "contasPU";
    private static volatile EntityManagerFactory emf;

    private static EntityManagerFactory getEntityManagerFactory() {
        EntityManagerFactory current = emf;
        if (current == null) {
            synchronized (JpaUtil.class) {
                current = emf;
                if (current == null) {
                    current = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT);
                    emf = current;
                }
            }
        }
        return current;
    }

    public static EntityManager getEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    public static void closeIfInitialized() {
        synchronized (JpaUtil.class) {
            if (emf != null && emf.isOpen()) {
                emf.close();
            }
            emf = null;
        }
    }

    public static void close() {
        closeIfInitialized();
    }
}