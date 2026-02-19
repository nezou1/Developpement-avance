package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.service;

import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.exception.BusinessConflictException;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.exception.NotFoundException;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.*;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.persistence.JpaUtil;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository.AnnonceRepository;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository.CategoryRepository;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository.UserRepository;

import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Service métier pour les annonces. Les transactions sont gérées ici (aucune dans les Servlets).
 */
public class AnnonceService {

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();
    private final Validator validator;

    public AnnonceService() {
        this(VALIDATOR);
    }

    public AnnonceService(Validator validator) {
        this.validator = validator;
    }

    private <T> T inTransaction(TransactionCallback<T> callback) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            T result = callback.execute(em);
            em.getTransaction().commit();
            return result;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public Annonce create(Annonce annonce) {
        return inTransaction(em -> {
            if (annonce.getAuthor() != null && annonce.getAuthor().getId() != null) {
                annonce.setAuthor(em.find(User.class, annonce.getAuthor().getId()));
            }
            if (annonce.getCategory() != null && annonce.getCategory().getId() != null) {
                annonce.setCategory(em.find(Category.class, annonce.getCategory().getId()));
            }
            AnnonceRepository repo = new AnnonceRepository(em);
            return repo.create(annonce);
        });
    }

    public Optional<Annonce> findById(Long id) {
        return inTransaction(em -> {
            AnnonceRepository repo = new AnnonceRepository(em);
            return repo.findById(id);
        });
    }

    /** Récupère une annonce avec auteur et catégorie chargés (pour affichage détail). */
    public Optional<Annonce> findByIdWithAuthorAndCategory(Long id) {
        return inTransaction(em -> {
            AnnonceRepository repo = new AnnonceRepository(em);
            return repo.findByIdWithAuthorAndCategory(id);
        });
    }

    public Annonce update(Annonce annonce) {
        return inTransaction(em -> {
            if (annonce.getAuthor() != null && annonce.getAuthor().getId() != null) {
                annonce.setAuthor(em.find(User.class, annonce.getAuthor().getId()));
            }
            if (annonce.getCategory() != null && annonce.getCategory().getId() != null) {
                annonce.setCategory(em.find(Category.class, annonce.getCategory().getId()));
            }
            AnnonceRepository repo = new AnnonceRepository(em);
            return repo.update(annonce);
        });
    }

    public void delete(Long id) {
        inTransaction(em -> {
            AnnonceRepository repo = new AnnonceRepository(em);
            repo.deleteById(id);
            return null;
        });
    }

    /**
     * Exercice 7 – Mise à jour avec règles métier : seul l'auteur, annonce non PUBLISHED.
     */
    public Annonce updateWithAuth(Annonce annonce, Long currentUserId) {
        if (currentUserId == null) {
            throw new BusinessConflictException("Authentification requise");
        }
        if (!currentUserId.equals(annonce.getAuthor().getId())) {
            throw new BusinessConflictException("Seul l'auteur peut modifier l'annonce");
        }
        if (annonce.getStatus() == AnnonceStatus.PUBLISHED) {
            throw new BusinessConflictException("Une annonce publiée ne peut plus être modifiée");
        }
        return update(annonce);
    }

    /**
     * Exercice 7 – Suppression avec règles métier : seul l'auteur, annonce doit être ARCHIVED.
     */
    public void deleteWithAuth(Long id, Long currentUserId) {
        if (currentUserId == null) {
            throw new BusinessConflictException("Authentification requise");
        }
        Annonce a = findById(id).orElseThrow(() -> new NotFoundException("Annonce inexistante"));
        if (!currentUserId.equals(a.getAuthor().getId())) {
            throw new BusinessConflictException("Seul l'auteur peut supprimer l'annonce");
        }
        if (a.getStatus() != AnnonceStatus.ARCHIVED) {
            throw new BusinessConflictException("Archivage obligatoire avant suppression");
        }
        delete(id);
    }

    public void publish(Long id) {
        inTransaction(em -> {
            AnnonceRepository repo = new AnnonceRepository(em);
            repo.findById(id).ifPresent(a -> {
                a.setStatus(AnnonceStatus.PUBLISHED);
                repo.update(a);
            });
            return null;
        });
    }

    public void archive(Long id) {
        inTransaction(em -> {
            AnnonceRepository repo = new AnnonceRepository(em);
            repo.findById(id).ifPresent(a -> {
                a.setStatus(AnnonceStatus.ARCHIVED);
                repo.update(a);
            });
            return null;
        });
    }

    public SearchResult<Annonce> search(String keyword, Long categoryId, AnnonceStatus status, int page, int pageSize) {
        return inTransaction(em -> {
            AnnonceRepository repo = new AnnonceRepository(em);
            List<Annonce> items = repo.search(keyword, categoryId, status, page, pageSize);
            long total = repo.countSearch(keyword, categoryId, status);
            return new SearchResult<>(items, total);
        });
    }

    public List<Category> findAllCategories() {
        return inTransaction(em -> {
            CategoryRepository repo = new CategoryRepository(em);
            return repo.findAll();
        });
    }

    public Optional<Category> findCategoryById(Long id) {
        return inTransaction(em -> {
            CategoryRepository repo = new CategoryRepository(em);
            return repo.findById(id);
        });
    }

    public Optional<User> findUserById(Long id) {
        return inTransaction(em -> {
            UserRepository repo = new UserRepository(em);
            return repo.findById(id);
        });
    }

    public Optional<User> findUserByUsername(String username) {
        return inTransaction(em -> {
            UserRepository repo = new UserRepository(em);
            return repo.findByUsername(username);
        });
    }

    /**
     * Vérifie les contraintes Bean Validation sur une entité.
     * Retourne les messages d'erreur ou une liste vide si valide.
     */
    public Set<ConstraintViolation<Annonce>> validate(Annonce annonce) {
        return validator.validate(annonce);
    }

    @FunctionalInterface
    private interface TransactionCallback<T> {
        T execute(EntityManager em);
    }

    /** Résultat paginé. */
    public static class SearchResult<T> {
        private final List<T> items;
        private final long totalCount;

        public SearchResult(List<T> items, long totalCount) {
            this.items = items;
            this.totalCount = totalCount;
        }

        public List<T> getItems() {
            return items;
        }

        public long getTotalCount() {
            return totalCount;
        }
    }
}
