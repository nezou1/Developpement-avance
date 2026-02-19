package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.mapper;

import org.junit.jupiter.api.Test;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.AnnonceCreateRequestDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.AnnonceResponseDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.AnnonceUpdateRequestDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.AnnonceStatus;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Category;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.User;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Exercice 9 – Test unitaire : mapping DTO ↔ Entity (AnnonceMapper).
 */
class AnnonceMapperTest {

    @Test
    void toResponseDto_mapsAllFields() {
        User author = new User("alice", "alice@test.fr", "pass");
        author.setId(1L);
        Category cat = new Category("Véhicules");
        cat.setId(2L);
        Annonce a = new Annonce();
        a.setId(10L);
        a.setTitle("Titre");
        a.setDescription("Desc");
        a.setAdress("Paris");
        a.setMail("a@b.fr");
        a.setDate(Instant.EPOCH);
        a.setStatus(AnnonceStatus.PUBLISHED);
        a.setAuthor(author);
        a.setCategory(cat);
        a.setVersion(1L);

        AnnonceResponseDto dto = AnnonceMapper.toResponseDto(a);

        assertNotNull(dto);
        assertEquals(10L, dto.getId());
        assertEquals("Titre", dto.getTitle());
        assertEquals("Desc", dto.getDescription());
        assertEquals(AnnonceStatus.PUBLISHED, dto.getStatus());
        assertEquals(1L, dto.getAuthorId());
        assertEquals("alice", dto.getAuthorUsername());
        assertEquals(2L, dto.getCategoryId());
        assertEquals("Véhicules", dto.getCategoryLabel());
        assertEquals(1L, dto.getVersion());
    }

    @Test
    void toResponseDto_nullReturnsNull() {
        assertNull(AnnonceMapper.toResponseDto(null));
    }

    @Test
    void applyUpdate_onlySetsNonNullFields() {
        Annonce entity = new Annonce();
        entity.setTitle("Old");
        entity.setDescription("OldDesc");
        AnnonceUpdateRequestDto dto = new AnnonceUpdateRequestDto();
        dto.setTitle("NewTitle");
        dto.setDescription(null);

        AnnonceMapper.applyUpdate(entity, dto);

        assertEquals("NewTitle", entity.getTitle());
        assertEquals("OldDesc", entity.getDescription());
    }
}
