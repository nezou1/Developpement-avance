package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.jaas;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.User;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.persistence.JpaUtil;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository.UserRepository;

import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.login.AppConfigurationEntry;
import javax.security.auth.login.Configuration;
import javax.security.auth.login.LoginContext;
import javax.security.auth.login.LoginException;
import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Bonus – Test unitaire DbLoginModule : authentification username/password via JAAS.
 */
class DbLoginModuleTest {

    private static Configuration previousConfig;

    @BeforeAll
    static void setup() {
        previousConfig = Configuration.getConfiguration();
        Configuration.setConfiguration(new Configuration() {
            @Override
            public AppConfigurationEntry[] getAppConfigurationEntry(String name) {
                if ("MasterAnnonceLogin".equals(name)) {
                    return new AppConfigurationEntry[]{
                            new AppConfigurationEntry(
                                    DbLoginModule.class.getName(),
                                    AppConfigurationEntry.LoginModuleControlFlag.REQUIRED,
                                    Map.of())
                    };
                }
                return null;
            }
        });
        seedUser();
    }

    @AfterAll
    static void tearDown() {
        if (previousConfig != null) {
            Configuration.setConfiguration(previousConfig);
        }
        JpaUtil.shutdown();
    }

    private static void seedUser() {
        var em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            User user = new User("testuser", "test@test.fr", "testpass");
            user.setCreatedAt(Instant.now());
            new UserRepository(em).create(user);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    @Test
    void login_success_returnsSubjectWithUserPrincipalAndRole() throws LoginException {
        CallbackHandler handler = new UsernamePasswordCallbackHandler("testuser", "testpass");
        LoginContext ctx = new LoginContext("MasterAnnonceLogin", handler);
        ctx.login();
        var subject = ctx.getSubject();
        assertNotNull(subject);
        var userPrincipal = SubjectHelper.getUserPrincipal(subject);
        assertTrue(userPrincipal.isPresent());
        assertEquals("testuser", userPrincipal.get().getName());
        assertTrue(userPrincipal.get().getUserId() > 0);
        assertTrue(subject.getPrincipals(RolePrincipal.class).stream().anyMatch(p -> "ROLE_USER".equals(p.getName())));
        ctx.logout();
    }

    @Test
    void login_invalidPassword_throwsLoginException() throws LoginException {
        CallbackHandler handler = new UsernamePasswordCallbackHandler("testuser", "wrong");
        LoginContext ctx = new LoginContext("MasterAnnonceLogin", handler);
        try {
            ctx.login();
            fail("expected LoginException");
        } catch (LoginException e) {
            // expected
        }
    }

    @Test
    void login_unknownUser_throwsLoginException() throws LoginException {
        CallbackHandler handler = new UsernamePasswordCallbackHandler("nobody", "any");
        LoginContext ctx = new LoginContext("MasterAnnonceLogin", handler);
        try {
            ctx.login();
            fail("expected LoginException");
        } catch (LoginException e) {
            // expected
        }
    }
}
