package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api;

import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.auth.TokenStore;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.LoginRequestDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.LoginResponseDto;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.jaas.SubjectHelper;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.jaas.UsernamePasswordCallbackHandler;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.login.LoginContext;
import javax.security.auth.login.LoginException;

/**
 * Exercice 5 – Authentification stateless.
 * Bonus : authentification via JAAS (LoginContext "MasterAnnonceLogin"), puis génération token, stockage mémoire.
 */
@Path("login")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LoginResource {

    private static final String JAAS_LOGIN_CONFIG = "MasterAnnonceLogin";

    @POST
    public Response login(LoginRequestDto dto) {
        if (dto == null || dto.getUsername() == null || dto.getPassword() == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        try {
            CallbackHandler handler = new UsernamePasswordCallbackHandler(dto.getUsername(), dto.getPassword());
            LoginContext loginContext = new LoginContext(JAAS_LOGIN_CONFIG, handler);
            loginContext.login();
            var subject = loginContext.getSubject();
            Long userId = SubjectHelper.getUserId(subject).orElse(null);
            loginContext.logout();
            if (userId == null) {
                return Response.status(Response.Status.UNAUTHORIZED).build();
            }
            String token = TokenStore.getInstance().createToken(userId);
            return Response.ok(new LoginResponseDto(token)).build();
        } catch (LoginException e) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
    }
}
