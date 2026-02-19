package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.AnnonceStatus;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Category;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.User;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.persistence.JpaUtil;

import jakarta.persistence.EntityManager;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Exercice 8 – Tests Repository (intégration) : H2 in-memory, jeu de données chargé avant les scénarios, pagination.
 */
class AnnonceRepositoryIntegrationTest {

    private static TestDataSeeder.SeededData data;

    @BeforeAll
    static void init() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            data = TestDataSeeder.loadMinimalDataset(em);
        } finally {
            em.close();
        }
    }

    @AfterAll
    static void shutdown() {
        JpaUtil.shutdown();
    }

    @Test
    void search_withPagination_returnsPageAndRespectsSize() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            AnnonceRepository repo = new AnnonceRepository(em);
            List<Annonce> page1 = repo.search(null, null, null, 1, 2);
            List<Annonce> page2 = repo.search(null, null, null, 2, 2);
            long total = repo.countSearch(null, null, null);

            assertTrue(total >= 7);
            assertEquals(2, page1.size());
            assertEquals(2, page2.size());
            assertNotEquals(page1.get(0).getId(), page2.get(0).getId());
        } finally {
            em.close();
        }
    }

    @Test
    void search_withKeyword_filtersByTitleOrDescription() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            AnnonceRepository repo = new AnnonceRepository(em);
            List<Annonce> found = repo.search("Vélo", null, null, 1, 10);
            long count = repo.countSearch("Vélo", null, null);

            assertTrue(count >= 2);
            assertTrue(found.stream().anyMatch(a -> a.getTitle().contains("Vélo")));
        } finally {
            em.close();
        }
    }

    @Test
    void search_withStatus_filterByStatus() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            AnnonceRepository repo = new AnnonceRepository(em);
            List<Annonce> drafts = repo.search(null, null, AnnonceStatus.DRAFT, 1, 20);
            long countDraft = repo.countSearch(null, null, AnnonceStatus.DRAFT);

            assertTrue(countDraft >= 4);
            assertTrue(drafts.stream().allMatch(a -> a.getStatus() == AnnonceStatus.DRAFT));
        } finally {
            em.close();
        }
    }

    @Test
    void search_withCategoryId_filterByCategory() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Long categoryId = data.categories.get(0).getId();
            AnnonceRepository repo = new AnnonceRepository(em);
            List<Annonce> found = repo.search(null, categoryId, null, 1, 20);
            long count = repo.countSearch(null, categoryId, null);

            assertTrue(count >= 3);
            assertTrue(found.stream().allMatch(a -> a.getCategory() != null && categoryId.equals(a.getCategory().getId())));
        } finally {
            em.close();
        }
    }

    @Test
    void findByIdWithAuthorAndCategory_returnsAnnonceWithAuthorAndCategoryLoaded() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            AnnonceRepository repo = new AnnonceRepository(em);
            List<Annonce> all = repo.search(null, null, null, 1, 1);
            assertFalse(all.isEmpty());
            Long id = all.get(0).getId();
            em.clear();
            var opt = repo.findByIdWithAuthorAndCategory(id);
            assertTrue(opt.isPresent());
            Annonce a = opt.get();
            assertNotNull(a.getAuthor());
            assertNotNull(a.getAuthor().getUsername());
        } finally {
            em.close();
        }
    }

    @Test
    void findByAuthor_withPagination_returnsOnlyAuthorAnnonces() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            User author = data.users.get(0);
            em.detach(author);
            author = em.find(User.class, author.getId());
            final Long authorId = author.getId();
            AnnonceRepository repo = new AnnonceRepository(em);
            List<Annonce> page1 = repo.findByAuthor(author, 1, 2);
            long total = repo.countByAuthor(author);

            assertTrue(total >= 4);
            assertEquals(2, page1.size());
            assertTrue(page1.stream().allMatch(a -> authorId.equals(a.getAuthor().getId())));
        } finally {
            em.close();
        }
    }
}
