package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.mapper;

import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.AnnonceCreateRequestDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.AnnonceResponseDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.AnnonceUpdateRequestDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Category;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.User;

/**
 * Mapping DTO ↔ Entity pour Annonce (pas de logique métier).
 */
public final class AnnonceMapper {

    private AnnonceMapper() {
    }

    public static AnnonceResponseDto toResponseDto(Annonce a) {
        if (a == null) return null;
        AnnonceResponseDto dto = new AnnonceResponseDto();
        dto.setId(a.getId());
        dto.setTitle(a.getTitle());
        dto.setDescription(a.getDescription());
        dto.setAdress(a.getAdress());
        dto.setMail(a.getMail());
        dto.setDate(a.getDate());
        dto.setStatus(a.getStatus());
        dto.setVersion(a.getVersion());
        if (a.getAuthor() != null) {
            dto.setAuthorId(a.getAuthor().getId());
            dto.setAuthorUsername(a.getAuthor().getUsername());
        }
        if (a.getCategory() != null) {
            dto.setCategoryId(a.getCategory().getId());
            dto.setCategoryLabel(a.getCategory().getLabel());
        }
        return dto;
    }

    /**
     * Crée une entité Annonce à partir du DTO de création.
     * author et category doivent être attachés par le service (via repository).
     */
    public static Annonce toEntity(AnnonceCreateRequestDto dto, User author, Category category) {
        if (dto == null) return null;
        Annonce a = new Annonce();
        a.setTitle(dto.getTitle());
        a.setDescription(dto.getDescription());
        a.setAdress(dto.getAdress());
        a.setMail(dto.getMail());
        a.setAuthor(author);
        a.setCategory(category);
        return a;
    }

    /**
     * Applique les champs du DTO de mise à jour sur l'entité (champs non null).
     */
    public static void applyUpdate(Annonce entity, AnnonceUpdateRequestDto dto) {
        if (dto == null || entity == null) return;
        if (dto.getTitle() != null) entity.setTitle(dto.getTitle());
        if (dto.getDescription() != null) entity.setDescription(dto.getDescription());
        if (dto.getAdress() != null) entity.setAdress(dto.getAdress());
        if (dto.getMail() != null) entity.setMail(dto.getMail());
    }
}
