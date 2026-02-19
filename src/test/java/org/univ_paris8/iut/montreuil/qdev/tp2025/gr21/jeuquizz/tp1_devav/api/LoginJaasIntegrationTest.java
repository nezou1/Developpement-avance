package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.auth.TokenStore;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.LoginRequestDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.jaas.SubjectHelper;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.User;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.persistence.JpaUtil;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository.UserRepository;

import javax.security.auth.login.AppConfigurationEntry;
import javax.security.auth.login.Configuration;
import javax.security.auth.login.LoginContext;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Bonus – Test intégration : login (JAAS) → récupérer token ; token valide → Subject avec identité.
 * Simule le flux : POST /api/login (LoginContext MasterAnnonceLogin) → token ;
 * puis LoginContext MasterAnnonceToken avec ce token → Subject avec UserPrincipal.
 */
class LoginJaasIntegrationTest {

    private static Configuration previousConfig;
    private static Long userId;

    @BeforeAll
    static void setup() {
        previousConfig = Configuration.getConfiguration();
        Configuration.setConfiguration(new TestJaasConfiguration());
        userId = seedUser();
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
            User u = new User("intuser", "int@test.fr", "intpass");
            u.setCreatedAt(Instant.now());
            new UserRepository(em).create(u);
            em.getTransaction().commit();
            return u.getId();
        } finally {
            em.close();
        }
    }

    @Test
    void loginViaJaas_returnsToken_thenTokenReconstructsSubject() throws Exception {
        LoginRequestDto dto = new LoginRequestDto();
        dto.setUsername("intuser");
        dto.setPassword("intpass");
        String token = performLogin(dto);
        assertNotNull(token);
        assertFalse(token.isEmpty());
        Long fromToken = TokenStore.getInstance().getUserId(token).orElse(null);
        assertEquals(userId, fromToken);
        var subject = performTokenLogin(token);
        assertNotNull(subject);
        assertEquals(userId, SubjectHelper.getUserId(subject).orElse(null));
    }

    private static String performLogin(LoginRequestDto dto) throws Exception {
        LoginContext ctx = new LoginContext("MasterAnnonceLogin",
                new org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.jaas.UsernamePasswordCallbackHandler(dto.getUsername(), dto.getPassword()));
        ctx.login();
        Long uid = SubjectHelper.getUserId(ctx.getSubject()).orElse(null);
        ctx.logout();
        if (uid == null) return null;
        return TokenStore.getInstance().createToken(uid);
    }

    private static javax.security.auth.Subject performTokenLogin(String token) throws Exception {
        LoginContext ctx = new LoginContext("MasterAnnonceToken",
                new org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.jaas.TokenCallbackHandler(token));
        ctx.login();
        return ctx.getSubject();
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
}
