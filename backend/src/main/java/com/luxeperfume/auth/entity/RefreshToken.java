package com.luxeperfume.auth.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name = "refresh_tokens")
public class RefreshToken {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id") private UserAccount user;
    @Column(name = "token_hash", nullable = false, unique = true, length = 255) private String tokenHash;
    @Column(name = "expires_at", nullable = false) private Instant expiresAt;
    @Column(name = "revoked_at") private Instant revokedAt;
    protected RefreshToken() {}
    public RefreshToken(UserAccount user, String tokenHash, Instant expiresAt) { this.user = user; this.tokenHash = tokenHash; this.expiresAt = expiresAt; }
    public UserAccount getUser() { return user; } public Instant getExpiresAt() { return expiresAt; } public boolean isRevoked() { return revokedAt != null; } public void revoke() { revokedAt = Instant.now(); }
}
