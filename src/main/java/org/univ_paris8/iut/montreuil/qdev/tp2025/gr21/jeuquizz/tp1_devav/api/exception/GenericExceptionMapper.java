package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.exception;

import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.ErrorResponseDto;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Toute exception non gérée → 500 + JSON normalisé (API utilisable).
 */
@Provider
public class GenericExceptionMapper implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable e) {
        ErrorResponseDto dto = new ErrorResponseDto(500, "Erreur interne du serveur");
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(dto).build();
    }
}
