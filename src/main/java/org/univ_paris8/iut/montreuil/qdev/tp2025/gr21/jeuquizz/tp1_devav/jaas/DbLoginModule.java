package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.jaas;

import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.User;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.persistence.JpaUtil;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.repository.UserRepository;

import javax.security.auth.Subject;
import javax.security.auth.callback.Callback;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.callback.NameCallback;
import javax.security.auth.callback.PasswordCallback;
import javax.security.auth.callback.UnsupportedCallbackException;
import javax.security.auth.login.LoginException;
import javax.security.auth.spi.LoginModule;
import java.io.IOException;
import java.security.Principal;
import java.util.Map;
import java.util.Optional;

/**
 * Bonus JAAS – LoginModule : authentification username/password en base.
 * Récupère les credentials via CallbackHandler (NameCallback, PasswordCallback),
 * vérifie via UserRepository, ajoute UserPrincipal et RolePrincipal au Subject en cas de succès.
 */
public class DbLoginModule implements LoginModule {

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
        NameCallback nameCallback = new NameCallback("username");
        PasswordCallback passwordCallback = new PasswordCallback("password", false);
        try {
            callbackHandler.handle(new Callback[]{nameCallback, passwordCallback});
        } catch (IOException | UnsupportedCallbackException e) {
            throw new LoginException("Callback error: " + e.getMessage());
        }
        String username = nameCallback.getName();
        char[] passwordChars = passwordCallback.getPassword();
        String password = passwordChars != null ? new String(passwordChars) : null;
        if (username == null || username.isBlank() || password == null) {
            throw new LoginException("Username and password required");
        }
        Optional<User> optUser = findUserByUsernameAndPassword(username, password);
        if (optUser.isEmpty()) {
            throw new LoginException("Invalid username or password");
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

    private static Optional<User> findUserByUsernameAndPassword(String username, String password) {
        var em = JpaUtil.getEntityManager();
        try {
            UserRepository repo = new UserRepository(em);
            return repo.findByUsername(username).filter(u -> password.equals(u.getPassword()));
        } finally {
            em.close();
        }
    }
}
