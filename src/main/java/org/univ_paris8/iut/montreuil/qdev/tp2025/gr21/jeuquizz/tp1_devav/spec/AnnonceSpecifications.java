package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.spec;

import org.springframework.data.jpa.domain.Specification;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.AnnonceStatus;

import jakarta.persistence.criteria.Predicate;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Ex. 3 – Recherche multi-critères via JpaSpecificationExecutor.
 */
public final class AnnonceSpecifications {

    private AnnonceSpecifications() {
    }

    public static Specification<Annonce> withFilters(String q, String statusStr,
                                                      Long categoryId, Long authorId,
                                                      String fromDateStr, String toDateStr) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (q != null && !q.isBlank()) {
                String pattern = "%" + q.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)
                ));
            }
            if (statusStr != null && !statusStr.isBlank()) {
                try {
                    AnnonceStatus status = AnnonceStatus.valueOf(statusStr.toUpperCase());
                    predicates.add(cb.equal(root.get("status"), status));
                } catch (IllegalArgumentException ignored) {
                }
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (authorId != null) {
                predicates.add(cb.equal(root.get("author").get("id"), authorId));
            }
            if (fromDateStr != null && !fromDateStr.isBlank()) {
                try {
                    Instant from = Instant.parse(fromDateStr);
                    predicates.add(cb.greaterThanOrEqualTo(root.get("date"), from));
                } catch (Exception ignored) {
                }
            }
            if (toDateStr != null && !toDateStr.isBlank()) {
                try {
                    Instant to = Instant.parse(toDateStr);
                    predicates.add(cb.lessThanOrEqualTo(root.get("date"), to));
                } catch (Exception ignored) {
                }
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
