package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository;

import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.AnnonceStatus;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Category;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.User;

import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.List;

/**
 * Ex. 8 – Chargement d'un jeu de données avant l'exécution des scénarios de test (H2 in-memory).
 */
public final class TestDataSeeder {

    private TestDataSeeder() {
    }

    public static User createUser(EntityManager em, String username, String email, String password) {
        User u = new User(username, email, password);
        u.setCreatedAt(Instant.now());
        em.persist(u);
        return u;
    }

    public static Category createCategory(EntityManager em, String label) {
        Category c = new Category(label);
        em.persist(c);
        return c;
    }

    public static Annonce createAnnonce(EntityManager em, String title, String description, User author, Category category, AnnonceStatus status) {
        Annonce a = new Annonce();
        a.setTitle(title);
        a.setDescription(description);
        a.setDate(Instant.now());
        a.setAuthor(author);
        a.setCategory(category);
        a.setStatus(status != null ? status : AnnonceStatus.DRAFT);
        em.persist(a);
        return a;
    }

    /**
     * Charge un jeu de données minimal : 2 users, 3 catégories, plusieurs annonces (pour pagination).
     */
    public static SeededData loadMinimalDataset(EntityManager em) {
        em.getTransaction().begin();
        User u1 = createUser(em, "user1", "user1@test.fr", "pass1");
        User u2 = createUser(em, "user2", "user2@test.fr", "pass2");
        Category c1 = createCategory(em, "Véhicules");
        Category c2 = createCategory(em, "Immobilier");
        Category c3 = createCategory(em, "Loisirs");
        em.flush();

        createAnnonce(em, "Vélo course", "Vélo de course rouge", u1, c1, AnnonceStatus.DRAFT);
        createAnnonce(em, "Appartement Paris", "Bel appartement avec vue", u1, c2, AnnonceStatus.PUBLISHED);
        createAnnonce(em, "Raquette tennis", "Raquette neuve", u2, c3, AnnonceStatus.DRAFT);
        createAnnonce(em, "Voiture diesel", "Peugeot 308", u2, c1, AnnonceStatus.PUBLISHED);
        createAnnonce(em, "Studio centre", "Studio meublé", u1, c2, AnnonceStatus.ARCHIVED);
        createAnnonce(em, "Ballon foot", "Ballon taille 5", u2, c3, AnnonceStatus.DRAFT);
        createAnnonce(em, "Vélo électrique", "VAE neuf", u1, c1, AnnonceStatus.DRAFT);

        em.getTransaction().commit();
        return new SeededData(List.of(u1, u2), List.of(c1, c2, c3));
    }

    public static class SeededData {
        public final List<User> users;
        public final List<Category> categories;

        public SeededData(List<User> users, List<Category> categories) {
            this.users = users;
            this.categories = categories;
        }
    }
}
