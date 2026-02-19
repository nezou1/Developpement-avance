package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api;

import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.auth.AuthFilter;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.exception.ConflictExceptionMapper;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.exception.GenericExceptionMapper;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.exception.NotFoundExceptionMapper;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.exception.ValidationExceptionMapper;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.User;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.persistence.JpaUtil;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository.TestDataSeeder;

import javax.security.auth.login.AppConfigurationEntry;
import javax.security.auth.login.Configuration;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Exercice 9 – Tests d'intégration REST : vérification payloads + codes HTTP (dont cas d'erreurs).
 */
class AnnonceApiIntegrationTest extends JerseyTest {

    private static Long testUserId;
    private static String testToken;

    @Override
    protected Application configure() {
        ResourceConfig config = new ResourceConfig();
        Set<Class<?>> classes = Set.of(
                HelloWorldResource.class,
                ParamsResource.class,
                AnnonceResource.class,
                LoginResource.class,
                AuthFilter.class,
                JacksonConfig.class,
                ValidationExceptionMapper.class,
                NotFoundExceptionMapper.class,
                ConflictExceptionMapper.class,
                GenericExceptionMapper.class
        );
        classes.forEach(config::register);
        return config;
    }

    @BeforeAll
    static void seedAndLogin() {
        Configuration.setConfiguration(new TestJaasConfiguration());
        jakarta.persistence.EntityManager em = JpaUtil.getEntityManager();
        try {
            var data = TestDataSeeder.loadMinimalDataset(em);
            testUserId = data.users.get(0).getId();
        } finally {
            em.close();
        }
        testToken = null;
    }

    private static class TestJaasConfiguration extends Configuration {
        @Override
        public AppConfigurationEntry[] getAppConfigurationEntry(String name) {
            if ("MasterAnnonceLogin".equals(name)) {
                return new AppConfigurationEntry[]{
                        new AppConfigurationEntry(
                                org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.jaas.DbLoginModule.class.getName(),
                                AppConfigurationEntry.LoginModuleControlFlag.REQUIRED,
                                java.util.Map.of())
                };
            }
            if ("MasterAnnonceToken".equals(name)) {
                return new AppConfigurationEntry[]{
                        new AppConfigurationEntry(
                                org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.jaas.TokenLoginModule.class.getName(),
                                AppConfigurationEntry.LoginModuleControlFlag.REQUIRED,
                                java.util.Map.of())
                };
            }
            return null;
        }
    }

    @AfterAll
    static void shutdown() {
        JpaUtil.shutdown();
    }

    private String getToken() {
        if (testToken != null) return testToken;
        Response r = target("login").request()
                .post(Entity.json("{\"username\":\"user1\",\"password\":\"pass1\"}"));
        assertEquals(200, r.getStatus());
        String body = r.readEntity(String.class);
        assertTrue(body.contains("token"));
        testToken = body.replaceAll(".*\"token\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        return testToken;
    }

    @Test
    void helloWorld_returns200_andJsonMessage() {
        Response r = target("helloWorld").request().get();
        assertEquals(200, r.getStatus());
        String body = r.readEntity(String.class);
        assertTrue(body.contains("message"));
        assertTrue(body.contains("Hello World"));
    }

    @Test
    void params_queryParams_returns200_withParamsInBody() {
        Response r = target("params").queryParam("name", "foo").queryParam("age", 25).request().get();
        assertEquals(200, r.getStatus());
        String body = r.readEntity(String.class);
        assertTrue(body.contains("foo") || body.contains("queryName"));
        assertTrue(body.contains("25") || body.contains("queryAge"));
    }

    @Test
    void annonces_withoutToken_returns401() {
        Response r = target("annonces").request().get();
        assertEquals(401, r.getStatus());
    }

    @Test
    void annonces_withToken_returns200_andPayloadWithItems() {
        String token = getToken();
        Response r = target("annonces").request()
                .header("Authorization", "Bearer " + token)
                .get();
        String body = r.readEntity(String.class);
        assertEquals(200, r.getStatus(), "body=" + body);
        assertTrue(body.contains("items"));
        assertTrue(body.contains("totalCount") || body.contains("page"));
    }

    @Test
    void annonces_getById_notFound_returns404() {
        String token = getToken();
        Response r = target("annonces/999999").request()
                .header("Authorization", "Bearer " + token)
                .get();
        String body = r.readEntity(String.class);
        assertEquals(404, r.getStatus(), "body=" + body);
        assertTrue(body.contains("code") || body.contains("message"));
    }

    @Test
    void login_invalidCredentials_returns401() {
        Response r = target("login").request()
                .post(Entity.json("{\"username\":\"bad\",\"password\":\"bad\"}"));
        assertEquals(401, r.getStatus());
    }

    @Test
    void login_valid_returns200_andToken() {
        Response r = target("login").request()
                .post(Entity.json("{\"username\":\"user1\",\"password\":\"pass1\"}"));
        assertEquals(200, r.getStatus());
        String body = r.readEntity(String.class);
        assertTrue(body.contains("token"));
    }
}
