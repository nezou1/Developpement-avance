package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.jaas;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.auth.TokenStore;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.User;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.persistence.JpaUtil;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository.UserRepository;

import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.login.AppConfigurationEntry;
import javax.security.auth.login.Configuration;
import javax.security.auth.login.LoginContext;
import javax.security.auth.login.LoginException;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Bonus – Test unitaire TokenLoginModule : token valide → Subject ; token invalide/absent → LoginException.
 */
class TokenLoginModuleTest {

    private static Configuration previousConfig;
    private static Long testUserId;

    @BeforeAll
    static void setup() {
        previousConfig = Configuration.getConfiguration();
        Configuration.setConfiguration(new Configuration() {
            @Override
            public AppConfigurationEntry[] getAppConfigurationEntry(String name) {
                if ("MasterAnnonceToken".equals(name)) {
                    return new AppConfigurationEntry[]{
                            new AppConfigurationEntry(
                                    TokenLoginModule.class.getName(),
                                    AppConfigurationEntry.LoginModuleControlFlag.REQUIRED,
                                    java.util.Map.of())
                    };
                }
                return null;
            }
        });
        testUserId = seedUser();
    }

    @AfterAll
    static void tearDown() {
        if (previousConfig != null) {
            Configuration.setConfiguration(previousConfig);
        }
        JpaUtil.shutdown();
    }

    private static Long seedUser() {
        var em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            User user = new User("tokenuser", "token@test.fr", "pwd");
            user.setCreatedAt(Instant.now());
            new UserRepository(em).create(user);
            em.getTransaction().commit();
            return user.getId();
        } finally {
            em.close();
        }
    }

    @Test
    void validToken_returnsSubjectWithUserPrincipal() throws LoginException {
        String token = TokenStore.getInstance().createToken(testUserId);
        CallbackHandler handler = new TokenCallbackHandler(token);
        LoginContext ctx = new LoginContext("MasterAnnonceToken", handler);
        ctx.login();
        var subject = ctx.getSubject();
        assertNotNull(subject);
        assertEquals(testUserId, SubjectHelper.getUserId(subject).orElse(null));
        assertTrue(SubjectHelper.getUserPrincipal(subject).isPresent());
        assertEquals("tokenuser", SubjectHelper.getUserPrincipal(subject).get().getName());
        ctx.logout();
    }

    @Test
    void invalidToken_throwsLoginException() throws LoginException {
        CallbackHandler handler = new TokenCallbackHandler("invalid-token-12345");
        LoginContext ctx = new LoginContext("MasterAnnonceToken", handler);
        try {
            ctx.login();
            fail("expected LoginException");
        } catch (LoginException e) {
            // expected
        }
    }

    @Test
    void emptyToken_throwsLoginException() throws LoginException {
        CallbackHandler handler = new TokenCallbackHandler("");
        LoginContext ctx = new LoginContext("MasterAnnonceToken", handler);
        try {
            ctx.login();
            fail("expected LoginException");
        } catch (LoginException e) {
            // expected
        }
    }
}
