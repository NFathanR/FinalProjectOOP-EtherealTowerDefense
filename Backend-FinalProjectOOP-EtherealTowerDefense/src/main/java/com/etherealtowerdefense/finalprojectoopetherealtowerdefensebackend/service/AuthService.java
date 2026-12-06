package com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.service;

import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model.AuthToken;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model.GameUser;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.repository.AuthTokenRepository;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.repository.GameUserRepository;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.util.PasswordHasher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

@Service
public class AuthService {

    private static final Duration TOKEN_LIFETIME = Duration.ofDays(7);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final GameUserRepository users;
    private final AuthTokenRepository tokens;

    public AuthService(GameUserRepository users, AuthTokenRepository tokens) {
        this.users = users;
        this.tokens = tokens;
    }

    public GameUser register(String username, String password) {
        String name = username == null ? "" : username.trim();
        if (!name.matches("[A-Za-z0-9_]{3,32}")) {
            throw bad("Username 3-32 character:");
        }
        if (password == null || password.length() < 6) {
            throw bad("Password minimum 6 character");
        }
        if (users.existsByUsername(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username used!");
        }
        try {
            return users.save(new GameUser(name, PasswordHasher.hash(password)));
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username used!");
        }
    }

    public AuthToken login(String username, String password) {
        if (username == null || password == null) {
            throw bad("Username and password are required.");
        }
        GameUser user = users.findByUsername(username.trim())
            .filter(u -> PasswordHasher.matches(password, u.getPasswordHash()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Incorrect username or password."));
        return tokens.save(new AuthToken(newToken(), user, Instant.now().plus(TOKEN_LIFETIME)));
    }

    public void logout(String authorizationHeader) {
        AuthToken stored = tokens.findById(extractToken(authorizationHeader))
                .orElseThrow(AuthService::unauthorized);
        tokens.delete(stored);
    }

    /** Called by endpoints that require authentication: returns the token owner or throws 401. */
    public GameUser requireUser(String authorizationHeader) {
        AuthToken stored = tokens.findById(extractToken(authorizationHeader))
            .orElseThrow(AuthService::unauthorized);
        if (stored.getExpiresAt().isBefore(Instant.now())) {
            tokens.delete(stored);
            throw unauthorized();
        }
        return stored.getUser();
    }

    private static String extractToken(String header) {
        if (header == null || !header.startsWith("Bearer ")) {
            throw unauthorized();
        }
        String token = header.substring("Bearer ".length()).trim();
        if (token.isEmpty()) {
            throw unauthorized();
        }
        return token;
    }

    private static String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static ResponseStatusException unauthorized() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated or invalid token.");
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
