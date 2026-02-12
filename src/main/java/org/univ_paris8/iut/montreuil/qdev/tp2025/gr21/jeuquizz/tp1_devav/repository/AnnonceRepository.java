package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository;

import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.AnnonceStatus;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Category;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.User;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

/**
 * Repository (DAO JPA) pour l'entité Annonce. Utilisation exclusive de JPQL.
 * CRUD, recherche par mot-clé, filtrage par catégorie et statut, pagination.
 */
public class AnnonceRepository {

    private final EntityManager em;

    public AnnonceRepository(EntityManager em) {
        this.em = em;
    }

    public Annonce create(Annonce annonce) {
        em.persist(annonce);
        return annonce;
    }

    public Optional<Annonce> findById(Long id) {
        Annonce a = em.find(Annonce.class, id);
        return Optional.ofNullable(a);
    }

    /** Charge l'annonce avec author et category (évite LazyInitializationException en vue). */
    public Optional<Annonce> findByIdWithAuthorAndCategory(Long id) {
        try {
            Annonce a = em.createQuery(
                    "SELECT a FROM Annonce a LEFT JOIN FETCH a.author LEFT JOIN FETCH a.category WHERE a.id = :id",
                    Annonce.class)
                    .setParameter("id", id)
                    .getSingleResult();
            return Optional.of(a);
        } catch (jakarta.persistence.NoResultException e) {
            return Optional.empty();
        }
    }

    public List<Annonce> findAll() {
        return em.createQuery("SELECT a FROM Annonce a ORDER BY a.date DESC", Annonce.class)
                .getResultList();
    }

    public Annonce update(Annonce annonce) {
        return em.merge(annonce);
    }

    public void delete(Annonce annonce) {
        em.remove(em.contains(annonce) ? annonce : em.merge(annonce));
    }

    public void deleteById(Long id) {
        findById(id).ifPresent(this::delete);
    }

    /**
     * Recherche par mot-clé (titre ou description), filtres optionnels, pagination.
     */
    public List<Annonce> search(String keyword, Long categoryId, AnnonceStatus status, int page, int pageSize) {
        StringBuilder jpql = new StringBuilder("SELECT DISTINCT a FROM Annonce a LEFT JOIN FETCH a.author LEFT JOIN FETCH a.category WHERE 1=1");
        if (keyword != null && !keyword.isBlank()) {
            jpql.append(" AND (LOWER(a.title) LIKE LOWER(:keyword) OR LOWER(a.description) LIKE LOWER(:keyword))");
        }
        if (categoryId != null) {
            jpql.append(" AND a.category.id = :categoryId");
        }
        if (status != null) {
            jpql.append(" AND a.status = :status");
        }
        jpql.append(" ORDER BY a.date DESC");

        TypedQuery<Annonce> q = em.createQuery(jpql.toString(), Annonce.class);
        if (keyword != null && !keyword.isBlank()) {
            q.setParameter("keyword", "%" + keyword.trim() + "%");
        }
        if (categoryId != null) {
            q.setParameter("categoryId", categoryId);
        }
        if (status != null) {
            q.setParameter("status", status);
        }
        q.setFirstResult((page - 1) * pageSize);
        q.setMaxResults(pageSize);
        return q.getResultList();
    }

    /**
     * Compte total pour la recherche (mêmes critères que search), pour la pagination.
     */
    public long countSearch(String keyword, Long categoryId, AnnonceStatus status) {
        StringBuilder jpql = new StringBuilder("SELECT COUNT(a) FROM Annonce a WHERE 1=1");
        if (keyword != null && !keyword.isBlank()) {
            jpql.append(" AND (LOWER(a.title) LIKE LOWER(:keyword) OR LOWER(a.description) LIKE LOWER(:keyword))");
        }
        if (categoryId != null) {
            jpql.append(" AND a.category.id = :categoryId");
        }
        if (status != null) {
            jpql.append(" AND a.status = :status");
        }

        TypedQuery<Long> q = em.createQuery(jpql.toString(), Long.class);
        if (keyword != null && !keyword.isBlank()) {
            q.setParameter("keyword", "%" + keyword.trim() + "%");
        }
        if (categoryId != null) {
            q.setParameter("categoryId", categoryId);
        }
        if (status != null) {
            q.setParameter("status", status);
        }
        return q.getSingleResult();
    }

    public List<Annonce> findByAuthor(User author, int page, int pageSize) {
        return em.createQuery("SELECT a FROM Annonce a WHERE a.author = :author ORDER BY a.date DESC", Annonce.class)
                .setParameter("author", author)
                .setFirstResult((page - 1) * pageSize)
                .setMaxResults(pageSize)
                .getResultList();
    }

    public long countByAuthor(User author) {
        return em.createQuery("SELECT COUNT(a) FROM Annonce a WHERE a.author = :author", Long.class)
                .setParameter("author", author)
                .getSingleResult();
    }
}
