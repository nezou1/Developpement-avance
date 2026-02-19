package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.jaas;

import javax.security.auth.Subject;
import java.security.Principal;
import java.util.Optional;

/**
 * Utilitaire pour extraire l'userId du Subject authentifié par JAAS.
 */
public final class SubjectHelper {

    private SubjectHelper() {
    }

    public static Optional<Long> getUserId(Subject subject) {
        if (subject == null) return Optional.empty();
        return subject.getPrincipals(UserPrincipal.class).stream()
                .findFirst()
                .map(UserPrincipal::getUserId);
    }

    public static Optional<UserPrincipal> getUserPrincipal(Subject subject) {
        if (subject == null) return Optional.empty();
        return subject.getPrincipals(UserPrincipal.class).stream().findFirst();
    }
}
