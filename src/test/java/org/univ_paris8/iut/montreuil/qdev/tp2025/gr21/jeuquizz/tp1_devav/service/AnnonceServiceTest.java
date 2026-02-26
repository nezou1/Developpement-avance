package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.AnnonceCreateRequestDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.AnnonceResponseDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.AnnonceUpdateRequestDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.exception.BusinessConflictException;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.exception.NotFoundException;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.mapper.AnnonceMapper;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.AnnonceStatus;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.User;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository.AnnonceRepository;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository.CategoryRepository;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository.UserRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Ex. 7 – Tests unitaires Service, Mockito, règles métier, cas d'erreur.
 */
@ExtendWith(MockitoExtension.class)
class AnnonceServiceTest {

    @Mock
    private AnnonceRepository annonceRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AnnonceMapper annonceMapper;

    @InjectMocks
    private AnnonceService annonceService;

    private User author;
    private Annonce annonce;

    @BeforeEach
    void setUp() {
        author = new User("alice", "alice@test.com", "hashed");
        author.setId(1L);

        annonce = new Annonce();
        annonce.setId(10L);
        annonce.setTitle("Titre original");
        annonce.setStatus(AnnonceStatus.DRAFT);
        annonce.setAuthor(author);
    }

    // --- findById ---

    @Test
    void findById_empty_returnsEmpty() {
        when(annonceRepository.findByIdWithAuthorAndCategory(999L)).thenReturn(Optional.empty());
        assertThat(annonceService.findById(999L)).isEmpty();
    }

    @Test
    void findById_exists_returnsDto() {
        AnnonceResponseDto dto = new AnnonceResponseDto();
        dto.setId(10L);
        when(annonceRepository.findByIdWithAuthorAndCategory(10L)).thenReturn(Optional.of(annonce));
        when(annonceMapper.toResponseDto(annonce)).thenReturn(dto);

        assertThat(annonceService.findById(10L)).contains(dto);
    }

    // --- create ---

    @Test
    void create_validDto_returnsDto() {
        AnnonceCreateRequestDto dto = new AnnonceCreateRequestDto();
        dto.setTitle("Nouvelle annonce");
        dto.setAuthorId(1L);

        AnnonceResponseDto responseDto = new AnnonceResponseDto();
        responseDto.setTitle("Nouvelle annonce");

        when(userRepository.findById(1L)).thenReturn(Optional.of(author));
        when(annonceMapper.toEntity(dto, author, null)).thenReturn(annonce);
        when(annonceRepository.save(annonce)).thenReturn(annonce);
        when(annonceMapper.toResponseDto(annonce)).thenReturn(responseDto);

        AnnonceResponseDto result = annonceService.create(dto);
        assertThat(result.getTitle()).isEqualTo("Nouvelle annonce");
    }

    // --- update ---

    @Test
    void update_byNonAuthor_throwsConflict() {
        when(annonceRepository.findByIdWithAuthorAndCategory(10L)).thenReturn(Optional.of(annonce));

        AnnonceUpdateRequestDto dto = new AnnonceUpdateRequestDto();
        dto.setTitle("Nouveau titre");

        assertThatThrownBy(() -> annonceService.update(10L, dto, 99L))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessageContaining("auteur");
    }

    @Test
    void update_publishedAnnonce_throwsConflict() {
        annonce.setStatus(AnnonceStatus.PUBLISHED);
        when(annonceRepository.findByIdWithAuthorAndCategory(10L)).thenReturn(Optional.of(annonce));

        AnnonceUpdateRequestDto dto = new AnnonceUpdateRequestDto();
        dto.setTitle("Nouveau titre");

        assertThatThrownBy(() -> annonceService.update(10L, dto, 1L))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessageContaining("publiée");
    }

    // --- delete ---

    @Test
    void delete_byNonAuthor_throwsConflict() {
        annonce.setStatus(AnnonceStatus.ARCHIVED);
        when(annonceRepository.findByIdWithAuthorAndCategory(10L)).thenReturn(Optional.of(annonce));

        assertThatThrownBy(() -> annonceService.delete(10L, 99L))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessageContaining("auteur");
    }

    @Test
    void delete_nonArchivedAnnonce_throwsConflict() {
        annonce.setStatus(AnnonceStatus.DRAFT);
        when(annonceRepository.findByIdWithAuthorAndCategory(10L)).thenReturn(Optional.of(annonce));

        assertThatThrownBy(() -> annonceService.delete(10L, 1L))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessageContaining("Archivage");
    }

    // --- archive ---

    @Test
    void archive_setsStatusToArchived() {
        AnnonceResponseDto responseDto = new AnnonceResponseDto();
        responseDto.setStatus(AnnonceStatus.ARCHIVED);

        when(annonceRepository.findByIdWithAuthorAndCategory(10L)).thenReturn(Optional.of(annonce));
        when(annonceRepository.save(annonce)).thenReturn(annonce);
        when(annonceMapper.toResponseDto(annonce)).thenReturn(responseDto);

        AnnonceResponseDto result = annonceService.archive(10L);

        verify(annonceRepository).save(annonce);
        assertThat(annonce.getStatus()).isEqualTo(AnnonceStatus.ARCHIVED);
        assertThat(result.getStatus()).isEqualTo(AnnonceStatus.ARCHIVED);
    }

    @Test
    void archive_notFound_throwsNotFound() {
        when(annonceRepository.findByIdWithAuthorAndCategory(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> annonceService.archive(999L))
                .isInstanceOf(NotFoundException.class);
    }
}
