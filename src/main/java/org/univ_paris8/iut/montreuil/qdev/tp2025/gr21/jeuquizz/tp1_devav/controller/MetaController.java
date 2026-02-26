package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Ex. 3 – Introspection : champs filtrables / triables exposés via réflexion.
 */
@RestController
@RequestMapping("/api/meta")
public class MetaController {

    private static final List<String> SORTABLE_FIELDS = Arrays.stream(Annonce.class.getDeclaredFields())
            .filter(f -> !java.lang.reflect.Modifier.isStatic(f.getModifiers()))
            .filter(f -> !"author".equals(f.getName()) && !"category".equals(f.getName()))
            .map(java.lang.reflect.Field::getName)
            .collect(Collectors.toList());

    @GetMapping("/annonces")
    public MetaAnnoncesDto annoncesMeta() {
        MetaAnnoncesDto dto = new MetaAnnoncesDto();
        dto.setSortableFields(SORTABLE_FIELDS);
        dto.setFilterableFields(List.of("q", "status", "categoryId", "authorId", "fromDate", "toDate"));
        return dto;
    }

    public static class MetaAnnoncesDto {
        private List<String> sortableFields;
        private List<String> filterableFields;

        public List<String> getSortableFields() {
            return sortableFields;
        }

        public void setSortableFields(List<String> sortableFields) {
            this.sortableFields = sortableFields;
        }

        public List<String> getFilterableFields() {
            return filterableFields;
        }

        public void setFilterableFields(List<String> filterableFields) {
            this.filterableFields = filterableFields;
        }
    }
}
