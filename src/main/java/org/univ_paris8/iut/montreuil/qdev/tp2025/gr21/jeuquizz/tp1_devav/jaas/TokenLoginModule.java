package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.jaas;

import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.auth.TokenStore;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.User;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.persistence.JpaUtil;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository.UserRepository;

import javax.security.auth.Subject;
import javax.security.auth.callback.Callback;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.callback.NameCallback;
import javax.security.auth.callback.UnsupportedCallbackException;
import javax.security.auth.login.LoginException;
import javax.security.auth.spi.LoginModule;
import java.io.IOException;
import java.util.Map;
import java.util.Optional;

/**
 * Bonus JAAS – LoginModule : authentification par token.
 * Reçoit le token via CallbackHandler (NameCallback réutilisé pour le token),
 * valide le token (TokenStore), charge l'User et peuple le Subject avec UserPrincipal + RolePrincipal.
 */
public class TokenLoginModule implements LoginModule {

    private static final String TOKEN_PROMPT = "token";

    private Subject subject;
    private CallbackHandler callbackHandler;
    private UserPrincipal userPrincipal;
    private RolePrincipal rolePrincipal;

    @Override
    public void initialize(Subject subject, CallbackHandler callbackHandler, Map<String, ?> sharedState, Map<String, ?> options) {
        this.subject = subject;
        this.callbackHandler = callbackHandler;
    }

    @Override
    public boolean login() throws LoginException {
        NameCallback tokenCallback = new NameCallback(TOKEN_PROMPT);
        try {
            callbackHandler.handle(new Callback[]{tokenCallback});
        } catch (IOException | UnsupportedCallbackException e) {
            throw new LoginException("Callback error: " + e.getMessage());
        }
        String token = tokenCallback.getName();
        if (token == null || token.isBlank()) {
            throw new LoginException("Token required");
        }
        Optional<Long> optUserId = TokenStore.getInstance().getUserId(token);
        if (optUserId.isEmpty()) {
            throw new LoginException("Invalid or expired token");
        }
        Optional<User> optUser = findUserById(optUserId.get());
        if (optUser.isEmpty()) {
            throw new LoginException("User not found");
        }
        User user = optUser.get();
        this.userPrincipal = new UserPrincipal(user.getUsername(), user.getId());
        this.rolePrincipal = new RolePrincipal("ROLE_USER");
        return true;
    }

    @Override
    public boolean commit() throws LoginException {
        if (userPrincipal != null && subject != null) {
            subject.getPrincipals().add(userPrincipal);
            subject.getPrincipals().add(rolePrincipal);
        }
        return true;
    }

    @Override
    public boolean abort() throws LoginException {
        userPrincipal = null;
        rolePrincipal = null;
        return true;
    }

    @Override
    public boolean logout() throws LoginException {
        if (subject != null) {
            subject.getPrincipals().remove(userPrincipal);
            subject.getPrincipals().remove(rolePrincipal);
        }
        userPrincipal = null;
        rolePrincipal = null;
        return true;
    }

    private static Optional<User> findUserById(long userId) {
        var em = JpaUtil.getEntityManager();
        try {
            UserRepository repo = new UserRepository(em);
            return repo.findById(userId);
        } finally {
            em.close();
        }
    }
}
