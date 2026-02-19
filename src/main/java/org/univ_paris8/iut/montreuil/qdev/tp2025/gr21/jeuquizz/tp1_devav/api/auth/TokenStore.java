package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.auth;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Stockage temporaire en mémoire : token → userId (Exercice 5).
 */
public final class TokenStore {

    private static final TokenStore INSTANCE = new TokenStore();
    private final Map<String, Long> tokenToUserId = new ConcurrentHashMap<>();

    public static TokenStore getInstance() {
        return INSTANCE;
    }

    private TokenStore() {
    }

    public String createToken(Long userId) {
        String token = UUID.randomUUID().toString();
        tokenToUserId.put(token, userId);
        return token;
    }

    public Optional<Long> getUserId(String token) {
        return Optional.ofNullable(tokenToUserId.get(token));
    }

    public void removeToken(String token) {
        tokenToUserId.remove(token);
    }
}
