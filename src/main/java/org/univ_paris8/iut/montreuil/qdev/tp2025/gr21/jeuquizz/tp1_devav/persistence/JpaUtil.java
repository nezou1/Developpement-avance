package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Utilitaire pour obtenir un EntityManager (contexte JPA).
 * Unité de persistance : MasterAnnoncePU (définie dans persistence.xml).
 */
public final class JpaUtil {

    private static final String PERSISTENCE_UNIT_NAME = "MasterAnnoncePU";
    private static volatile EntityManagerFactory emf;

    private JpaUtil() {
    }

    /**
     * Retourne l'EntityManagerFactory (créée une seule fois).
     */
    public static EntityManagerFactory getEntityManagerFactory() {
        if (emf == null) {
            synchronized (JpaUtil.class) {
                if (emf == null) {
                    emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
                }
            }
        }
        return emf;
    }

    /**
     * Crée et retourne un nouvel EntityManager.
     * L'appelant doit le fermer (close) après usage.
     */
    public static EntityManager getEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    /**
     * Ferme l'EntityManagerFactory (à appeler au déploiement de l'application).
     */
    public static void shutdown() {
        if (emf != null && emf.isOpen()) {
            emf.close();
            emf = null;
        }
    }
}
