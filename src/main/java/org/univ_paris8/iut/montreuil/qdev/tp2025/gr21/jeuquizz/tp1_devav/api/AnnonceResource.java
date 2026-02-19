package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api;

import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.AnnonceCreateRequestDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.AnnonceResponseDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.AnnonceUpdateRequestDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.ErrorResponseDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.PageDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.auth.AuthFilter;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.mapper.AnnonceMapper;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.AnnonceStatus;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Category;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.exception.NotFoundException;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.User;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.service.AnnonceService;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Exercice 2 – API REST Annonce. Pas de logique métier ici, délégation au service.
 */
@Path("annonces")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AnnonceResource {

    @Context
    private ContainerRequestContext requestContext;

    private final AnnonceService annonceService = new AnnonceService();

    /** GET /api/annonces – Liste paginée (page, size, keyword, categoryId, status optionnels). */
    @GET
    public Response list(
            @QueryParam("page") Integer page,
            @QueryParam("size") Integer size,
            @QueryParam("keyword") String keyword,
            @QueryParam("categoryId") Long categoryId,
            @QueryParam("status") String statusStr) {
        int p = page == null || page < 1 ? 1 : page;
        int s = size == null || size < 1 ? 20 : Math.min(size, 100);
        AnnonceStatus status = parseStatus(statusStr);
        AnnonceService.SearchResult<Annonce> result = annonceService.search(keyword, categoryId, status, p, s);
        List<AnnonceResponseDto> items = result.getItems().stream()
                .map(AnnonceMapper::toResponseDto)
                .collect(Collectors.toList());
        PageDto<AnnonceResponseDto> pageDto = new PageDto<>(items, result.getTotalCount(), p, s);
        return Response.ok(pageDto).build();
    }

    /** GET /api/annonces/{id} – Détail. */
    @GET
    @Path("{id}")
    public Response getById(@PathParam("id") Long id) {
        return annonceService.findByIdWithAuthorAndCategory(id)
                .map(AnnonceMapper::toResponseDto)
                .map(dto -> Response.ok(dto).build())
                .orElse(Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorResponseDto(404, "Annonce inexistante"))
                        .build());
    }

    /** POST /api/annonces – Création (auteur = utilisateur connecté si authentifié, sinon authorId du DTO). */
    @POST
    public Response create(@Valid AnnonceCreateRequestDto dto) {
        if (dto == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        Long currentUserId = AuthFilter.getUserId(requestContext);
        Long authorId = currentUserId != null ? currentUserId : dto.getAuthorId();
        User author = authorId != null ? annonceService.findUserById(authorId).orElse(null) : null;
        if (author == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Auteur inexistant").build();
        }
        Category category = null;
        if (dto.getCategoryId() != null) {
            category = annonceService.findCategoryById(dto.getCategoryId()).orElse(null);
        }
        Annonce entity = AnnonceMapper.toEntity(dto, author, category);
        Annonce created = annonceService.create(entity);
        return Response.status(Response.Status.CREATED).entity(AnnonceMapper.toResponseDto(created)).build();
    }

    /** PUT /api/annonces/{id} – Mise à jour (règles métier : auteur uniquement, non PUBLISHED). */
    @PUT
    @Path("{id}")
    public Response update(@PathParam("id") Long id, @Valid AnnonceUpdateRequestDto dto) {
        if (dto == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        Annonce entity = annonceService.findByIdWithAuthorAndCategory(id)
                .orElseThrow(() -> new NotFoundException("Annonce inexistante"));
        AnnonceMapper.applyUpdate(entity, dto);
        if (dto.getCategoryId() != null) {
            annonceService.findCategoryById(dto.getCategoryId()).ifPresent(entity::setCategory);
        }
        Long currentUserId = AuthFilter.getUserId(requestContext);
        Annonce updated = annonceService.updateWithAuth(entity, currentUserId);
        return Response.ok(AnnonceMapper.toResponseDto(updated)).build();
    }

    /**
     * Bonus – PATCH /api/annonces/{id} – Mise à jour partielle.
     * Résultat attendu : même sémantique que PUT (seul l'auteur, annonce non PUBLISHED).
     * Seuls les champs présents dans le corps JSON sont modifiés ; les champs absents restent inchangés.
     * Réponse : 200 OK + annonce complète (AnnonceResponseDto), ou 404/409 comme pour PUT.
     */
    @PATCH
    @Path("{id}")
    public Response patch(@PathParam("id") Long id, @Valid AnnonceUpdateRequestDto dto) {
        if (dto == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        Annonce entity = annonceService.findByIdWithAuthorAndCategory(id)
                .orElseThrow(() -> new NotFoundException("Annonce inexistante"));
        AnnonceMapper.applyUpdate(entity, dto);
        if (dto.getCategoryId() != null) {
            annonceService.findCategoryById(dto.getCategoryId()).ifPresent(entity::setCategory);
        }
        Long currentUserId = AuthFilter.getUserId(requestContext);
        Annonce updated = annonceService.updateWithAuth(entity, currentUserId);
        return Response.ok(AnnonceMapper.toResponseDto(updated)).build();
    }

    /** DELETE /api/annonces/{id} – Suppression (règles métier : auteur uniquement, annonce ARCHIVED). */
    @DELETE
    @Path("{id}")
    public Response delete(@PathParam("id") Long id) {
        Long currentUserId = AuthFilter.getUserId(requestContext);
        annonceService.deleteWithAuth(id, currentUserId);
        return Response.noContent().build();
    }

    private static AnnonceStatus parseStatus(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return AnnonceStatus.valueOf(s.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
