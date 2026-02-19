package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api;

import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.auth.AuthFilter;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.exception.*;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.persistence.JpaUtil;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository.TestDataSeeder;

import jakarta.ws.rs.core.Application;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Ex. 10 – Tests de charge simples : enchaînement de requêtes, vérification du temps total.
 */
class LoadTest extends JerseyTest {

    @Override
    protected Application configure() {
        ResourceConfig config = new ResourceConfig();
        Set<Class<?>> classes = Set.of(
                HelloWorldResource.class,
                ParamsResource.class,
                AnnonceResource.class,
                LoginResource.class,
                AuthFilter.class,
                ValidationExceptionMapper.class,
                NotFoundExceptionMapper.class,
                ConflictExceptionMapper.class,
                GenericExceptionMapper.class
        );
        classes.forEach(config::register);
        return config;
    }

    @BeforeAll
    static void seed() {
        var em = JpaUtil.getEntityManager();
        try {
            TestDataSeeder.loadMinimalDataset(em);
        } finally {
            em.close();
        }
    }

    @AfterAll
    static void shutdown() {
        JpaUtil.shutdown();
    }

    @Test
    void repeatedGetHelloWorld_completesWithinReasonableTime() {
        int iterations = 100;
        long start = System.currentTimeMillis();
        for (int i = 0; i < iterations; i++) {
            int status = target("helloWorld").request().get().getStatus();
            assertEquals(200, status);
        }
        long elapsed = System.currentTimeMillis() - start;
        assertTrue(elapsed < 30_000, "100 requêtes devraient s'exécuter en moins de 30 s, pris " + elapsed + " ms");
    }
}
