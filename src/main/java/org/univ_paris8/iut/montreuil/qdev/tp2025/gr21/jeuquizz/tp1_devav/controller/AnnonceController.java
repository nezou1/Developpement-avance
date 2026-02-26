package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.controller;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.AnnonceCreateRequestDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.AnnonceResponseDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.AnnonceUpdateRequestDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.PageDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.service.AnnonceService;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.spec.AnnonceSpecifications;

import java.util.List;

/**
 * Ex. 2 – REST Spring MVC. DTO uniquement, pas de logique métier.
 */
@RestController
@RequestMapping("/api/annonces")
public class AnnonceController {

    private final AnnonceService annonceService;

    public AnnonceController(AnnonceService annonceService) {
        this.annonceService = annonceService;
    }

    @GetMapping
    public PageDto<AnnonceResponseDto> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long authorId,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Specification<Annonce> spec = AnnonceSpecifications.withFilters(q, status, categoryId, authorId, fromDate, toDate);
        Sort order = (sort != null && sort.equalsIgnoreCase("date,asc"))
                ? Sort.by(Sort.Direction.ASC, "date")
                : Sort.by(Sort.Direction.DESC, "date");
        Pageable pageable = PageRequest.of(page - 1, Math.min(size, 100), order);
        Page<AnnonceResponseDto> result = annonceService.findAll(spec, pageable);
        return new PageDto<>(result.getContent(), result.getTotalElements(), page, size);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AnnonceResponseDto> getById(@PathVariable Long id) {
        return annonceService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<AnnonceResponseDto> create(@Valid @RequestBody AnnonceCreateRequestDto dto) {
        AnnonceResponseDto created = annonceService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AnnonceResponseDto> update(@PathVariable Long id,
                                                     @Valid @RequestBody AnnonceUpdateRequestDto dto) {
        Long currentUserId = currentUserId();
        AnnonceResponseDto updated = annonceService.update(id, dto, currentUserId);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AnnonceResponseDto> patch(@PathVariable Long id,
                                                    @RequestBody AnnonceUpdateRequestDto dto) {
        Long currentUserId = currentUserId();
        AnnonceResponseDto updated = annonceService.patch(id, dto, currentUserId);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        annonceService.delete(id, currentUserId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/archive")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AnnonceResponseDto> archive(@PathVariable Long id) {
        return ResponseEntity.ok(annonceService.archive(id));
    }

    private Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) return null;
        try {
            return Long.parseLong(auth.getPrincipal().toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
