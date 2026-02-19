package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.jaas.SubjectHelper;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.jaas.TokenCallbackHandler;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.PreMatching;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import javax.security.auth.Subject;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.login.LoginContext;
import javax.security.auth.login.LoginException;
import java.io.IOException;
import java.util.List;

/**
 * Exercice 6 – Filtre de sécurité.
 * Bonus : reconstruction de l'identité via JAAS (LoginContext "MasterAnnonceToken") à chaque requête protégée.
 */
@Provider
@PreMatching
public class AuthFilter implements ContainerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(AuthFilter.class);
    private static final String BEARER = "Bearer ";
    private static final String USER_ID_PROPERTY = "userId";
    private static final String SUBJECT_PROPERTY = "subject";
    private static final String JAAS_TOKEN_CONFIG = "MasterAnnonceToken";

    /** Chemins qui ne nécessitent pas d'authentification. */
    private static final List<String> PUBLIC_PATHS = List.of("login", "helloWorld", "params");

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String path = requestContext.getUriInfo().getPath();
        if (isPublicPath(path)) {
            return;
        }
        String auth = requestContext.getHeaderString(HttpHeaders.AUTHORIZATION);
        if (auth == null || !auth.startsWith(BEARER)) {
            log.debug("path={} auth=missing result=401", path);
            requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED).build());
            return;
        }
        String token = auth.substring(BEARER.length()).trim();
        try {
            CallbackHandler handler = new TokenCallbackHandler(token);
            LoginContext loginContext = new LoginContext(JAAS_TOKEN_CONFIG, handler);
            loginContext.login();
            Subject subject = loginContext.getSubject();
            SubjectHelper.getUserId(subject).ifPresentOrElse(
                    userId -> {
                        requestContext.setProperty(USER_ID_PROPERTY, userId);
                        requestContext.setProperty(SUBJECT_PROPERTY, subject);
                    },
                    () -> requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED).build())
            );
        } catch (LoginException e) {
            log.debug("path={} token=invalid result=401", path);
            requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED).build());
        }
    }

    private static boolean isPublicPath(String path) {
        if (path == null || path.isEmpty()) return true;
        String first = path.split("/")[0];
        return PUBLIC_PATHS.contains(first);
    }

    /** Récupère l'userId mis par le filtre (utilisé par les ressources). */
    public static Long getUserId(ContainerRequestContext requestContext) {
        Object o = requestContext.getProperty(USER_ID_PROPERTY);
        return o instanceof Long ? (Long) o : null;
    }
}
