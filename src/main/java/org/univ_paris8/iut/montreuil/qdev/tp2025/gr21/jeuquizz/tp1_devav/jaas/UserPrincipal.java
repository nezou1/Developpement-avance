package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.jaas;

import java.security.Principal;
import java.util.Objects;

/**
 * Principal représentant l'identité utilisateur (username + userId) pour JAAS.
 */
public class UserPrincipal implements Principal {

    private final String username;
    private final long userId;

    public UserPrincipal(String username, long userId) {
        this.username = Objects.requireNonNull(username);
        this.userId = userId;
    }

    @Override
    public String getName() {
        return username;
    }

    public long getUserId() {
        return userId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserPrincipal that = (UserPrincipal) o;
        return userId == that.userId && username.equals(that.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username, userId);
    }
}
