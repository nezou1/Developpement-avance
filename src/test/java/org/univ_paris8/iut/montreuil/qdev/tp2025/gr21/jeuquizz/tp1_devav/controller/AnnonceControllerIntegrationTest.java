package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository.UserRepository;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Ex. 8 – Tests d'intégration REST, MockMvc. Ex. 9 – H2 en test.
 * Couvre : 401 sans token, 401 token invalide, 403 rôle insuffisant, login, CRUD.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AnnonceControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    // ---- Accès sans auth ----

    @Test
    void getAnnonces_withoutAuth_returns401() throws Exception {
        mockMvc.perform(get("/api/annonces"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getAnnonces_withAuth_returns200() throws Exception {
        mockMvc.perform(get("/api/annonces").with(user("1").roles("USER")))
                .andExpect(status().isOk());
    }

    // ---- Token invalide → 401 ----

    @Test
    void getAnnonces_withInvalidToken_returns401() throws Exception {
        mockMvc.perform(get("/api/annonces")
                        .header("Authorization", "Bearer invalid.jwt.token.here"))
                .andExpect(status().isUnauthorized());
    }

    // ---- Login ----

    @Test
    void login_validCredentials_returnsToken() throws Exception {
        String body = """
                {"username": "admin", "password": "admin"}
                """;
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void login_invalidCredentials_returns401() throws Exception {
        String body = """
                {"username": "admin", "password": "mauvais_mdp"}
                """;
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }

    // ---- Contrôle des rôles → 403 ----

    @Test
    @WithMockUser(username = "1", roles = {"USER"})
    void archiveAnnonce_withUserRole_returns403() throws Exception {
        mockMvc.perform(post("/api/annonces/1/archive"))
                .andExpect(status().isForbidden());
    }

    // ---- CRUD ----

    @Test
    @WithMockUser(username = "1", roles = {"USER", "ADMIN"})
    void getAnnonceById_notFound_returns404() throws Exception {
        mockMvc.perform(get("/api/annonces/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "1", roles = {"USER", "ADMIN"})
    void createAnnonce_withValidUser_returns201() throws Exception {
        var adminUser = userRepository.findByUsername("admin").orElseThrow();
        String body = """
                {
                  "title": "Annonce de test",
                  "description": "Description de test",
                  "authorId": %d
                }
                """.formatted(adminUser.getId());
        mockMvc.perform(post("/api/annonces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Annonce de test"))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }
}
