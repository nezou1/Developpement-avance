package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository;

import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Category;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import java.util.List;
import java.util.Optional;

/**
 * Repository (DAO JPA) pour l'entité Category. Utilisation exclusive de JPQL.
 */
public class CategoryRepository {

    private final EntityManager em;

    public CategoryRepository(EntityManager em) {
        this.em = em;
    }

    public Category create(Category category) {
        em.persist(category);
        return category;
    }

    public Optional<Category> findById(Long id) {
        Category c = em.find(Category.class, id);
        return Optional.ofNullable(c);
    }

    public List<Category> findAll() {
        return em.createQuery("SELECT c FROM Category c ORDER BY c.label", Category.class)
                .getResultList();
    }

    public Category update(Category category) {
        return em.merge(category);
    }

    public void delete(Category category) {
        em.remove(em.contains(category) ? category : em.merge(category));
    }

    public void deleteById(Long id) {
        findById(id).ifPresent(this::delete);
    }

    public Optional<Category> findByLabel(String label) {
        try {
            Category c = em.createQuery("SELECT c FROM Category c WHERE c.label = :label", Category.class)
                    .setParameter("label", label)
                    .getSingleResult();
            return Optional.of(c);
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }
}
