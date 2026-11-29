package com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "auth_tokens")
public class AuthToken {

    @Id
    @Column(length = 64)
    private String token;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private GameUser user;

    @Column(nullable = false)
    private Instant expiresAt;

    protected AuthToken() { }

    public AuthToken(String token, GameUser user, Instant expiresAt) {
        this.token = token;
        this.user = user;
        this.expiresAt = expiresAt;
    }

    public String getToken() { return token; }
    public GameUser getUser() { return user; }
    public Instant getExpiresAt() { return expiresAt; }
}
