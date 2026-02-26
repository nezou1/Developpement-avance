package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.exception.BusinessConflictException;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.exception.NotFoundException;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.mapper.AnnonceMapper;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.AnnonceStatus;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Category;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.User;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository.AnnonceRepository;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository.CategoryRepository;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository.UserRepository;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.AnnonceCreateRequestDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.AnnonceResponseDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.AnnonceUpdateRequestDto;

import java.util.List;
import java.util.Optional;

/**
 * Ex. 2 – Service Spring. Conversions via MapStruct.
 */
@Service
public class AnnonceService {

    private final AnnonceRepository annonceRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final AnnonceMapper annonceMapper;

    public AnnonceService(AnnonceRepository annonceRepository,
                          CategoryRepository categoryRepository,
                          UserRepository userRepository,
                          AnnonceMapper annonceMapper) {
        this.annonceRepository = annonceRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.annonceMapper = annonceMapper;
    }

    @Transactional(readOnly = true)
    public Page<AnnonceResponseDto> findAll(Specification<Annonce> spec, Pageable pageable) {
        return annonceRepository.findAll(spec, pageable).map(annonceMapper::toResponseDto);
    }

    @Transactional(readOnly = true)
    public Optional<AnnonceResponseDto> findById(Long id) {
        return annonceRepository.findByIdWithAuthorAndCategory(id).map(annonceMapper::toResponseDto);
    }

    @Transactional
    public AnnonceResponseDto create(AnnonceCreateRequestDto dto) {
        User author = userRepository.findById(dto.getAuthorId())
                .orElseThrow(() -> new BusinessConflictException("Auteur inexistant"));
        Category category = dto.getCategoryId() != null
                ? categoryRepository.findById(dto.getCategoryId()).orElse(null)
                : null;
        Annonce entity = annonceMapper.toEntity(dto, author, category);
        entity = annonceRepository.save(entity);
        return annonceMapper.toResponseDto(entity);
    }

    @Transactional
    public AnnonceResponseDto update(Long id, AnnonceUpdateRequestDto dto, Long currentUserId) {
        Annonce entity = annonceRepository.findByIdWithAuthorAndCategory(id)
                .orElseThrow(() -> new NotFoundException("Annonce inexistante"));
        if (currentUserId != null && !currentUserId.equals(entity.getAuthor().getId())) {
            throw new BusinessConflictException("Seul l'auteur peut modifier l'annonce");
        }
        if (entity.getStatus() == AnnonceStatus.PUBLISHED) {
            throw new BusinessConflictException("Une annonce publiée ne peut plus être modifiée");
        }
        annonceMapper.updateEntity(entity, dto);
        if (dto.getCategoryId() != null) {
            categoryRepository.findById(dto.getCategoryId()).ifPresent(entity::setCategory);
        }
        entity = annonceRepository.save(entity);
        return annonceMapper.toResponseDto(entity);
    }

    @Transactional
    public void delete(Long id, Long currentUserId) {
        Annonce a = annonceRepository.findByIdWithAuthorAndCategory(id)
                .orElseThrow(() -> new NotFoundException("Annonce inexistante"));
        if (currentUserId != null && !currentUserId.equals(a.getAuthor().getId())) {
            throw new BusinessConflictException("Seul l'auteur peut supprimer l'annonce");
        }
        if (a.getStatus() != AnnonceStatus.ARCHIVED) {
            throw new BusinessConflictException("Archivage obligatoire avant suppression");
        }
        annonceRepository.delete(a);
    }

    @Transactional(readOnly = true)
    public List<Category> findAllCategories() {
        return categoryRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<User> findUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public Optional<User> findUserById(Long id) {
        return userRepository.findById(id);
    }

    /** Ex. 2 Bonus – PATCH : mise à jour partielle, champs null ignorés. */
    @Transactional
    public AnnonceResponseDto patch(Long id, AnnonceUpdateRequestDto dto, Long currentUserId) {
        Annonce entity = annonceRepository.findByIdWithAuthorAndCategory(id)
                .orElseThrow(() -> new NotFoundException("Annonce inexistante"));
        if (currentUserId != null && !currentUserId.equals(entity.getAuthor().getId())) {
            throw new BusinessConflictException("Seul l'auteur peut modifier l'annonce");
        }
        if (entity.getStatus() == AnnonceStatus.PUBLISHED) {
            throw new BusinessConflictException("Une annonce publiée ne peut plus être modifiée");
        }
        annonceMapper.patchEntity(entity, dto);
        if (dto.getCategoryId() != null) {
            categoryRepository.findById(dto.getCategoryId()).ifPresent(entity::setCategory);
        }
        entity = annonceRepository.save(entity);
        return annonceMapper.toResponseDto(entity);
    }

    /** Ex. 6 – Archiver (réservé ADMIN). */
    @Transactional
    public AnnonceResponseDto archive(Long id) {
        Annonce a = annonceRepository.findByIdWithAuthorAndCategory(id)
                .orElseThrow(() -> new NotFoundException("Annonce inexistante"));
        a.setStatus(AnnonceStatus.ARCHIVED);
        a = annonceRepository.save(a);
        return annonceMapper.toResponseDto(a);
    }
}
