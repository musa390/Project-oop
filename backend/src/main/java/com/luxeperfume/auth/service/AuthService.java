package com.luxeperfume.auth.service;

import com.luxeperfume.auth.dto.AuthDtos.*;
import com.luxeperfume.auth.entity.*;
import com.luxeperfume.auth.repository.*;
import com.luxeperfume.security.AuthUser;
import com.luxeperfume.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class AuthService {
    public record UserRecord(long id, String email, String encodedPassword, String role, String displayName, String phone) {}
    private final UserAccountRepository users; private final RoleRepository roles; private final RefreshTokenRepository refreshTokens; private final PasswordEncoder encoder; private final JwtService jwt;
    public AuthService(UserAccountRepository users, RoleRepository roles, RefreshTokenRepository refreshTokens, PasswordEncoder encoder, JwtService jwt) { this.users = users; this.roles = roles; this.refreshTokens = refreshTokens; this.encoder = encoder; this.jwt = jwt; }
    @Transactional public UserRecord register(RegisterRequest r) {
        String email = r.email().toLowerCase().trim();
        if (users.existsByEmailIgnoreCase(email)) throw new IllegalArgumentException("Email already registered");
        Role customer = roles.findByName("CUSTOMER").orElseThrow(() -> new IllegalStateException("CUSTOMER role seed is missing"));
        String name = email.substring(0, email.indexOf('@'));
        UserAccount account = new UserAccount(email, email, encoder.encode(r.password()), name); account.getRoles().add(customer);
        return toRecord(users.save(account));
    }
    @Transactional(readOnly = true) public UserRecord authenticate(LoginRequest r) {
        UserAccount account = users.findByEmailIgnoreCase(r.email().trim()).filter(UserAccount::isActive).orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!encoder.matches(r.password(), account.getPasswordHash())) throw new IllegalArgumentException("Invalid email or password");
        return toRecord(account);
    }
    public String access(UserRecord u) { return jwt.createAccessToken(u.id(), u.email(), u.role()); }
    @Transactional public String newRefresh(UserRecord u) {
        String token = UUID.randomUUID() + "." + UUID.randomUUID();
        UserAccount account = users.findById(u.id()).orElseThrow();
        refreshTokens.save(new RefreshToken(account, hash(token), Instant.now().plus(7, ChronoUnit.DAYS)));
        return token;
    }
    @Transactional public UserRecord refresh(String token) {
        RefreshToken stored = refreshTokens.findByTokenHashAndRevokedAtIsNull(hash(token)).orElseThrow(() -> new IllegalArgumentException("Refresh token invalid or already used"));
        if (stored.getExpiresAt().isBefore(Instant.now())) { stored.revoke(); throw new IllegalArgumentException("Refresh token expired"); }
        stored.revoke(); return toRecord(stored.getUser());
    }
    @Transactional public void revoke(String token) { if (token != null) refreshTokens.findByTokenHashAndRevokedAtIsNull(hash(token)).ifPresent(RefreshToken::revoke); }
    public AuthUser principal(UserRecord u) { return new AuthUser(u.id(), u.email(), u.role()); }
    private UserRecord toRecord(UserAccount u) { String role = u.getRoles().stream().map(Role::getName).findFirst().orElse("CUSTOMER"); return new UserRecord(u.getId(), u.getEmail(), u.getPasswordHash(), role, u.getFirstName(), u.getPhone()); }
    private String hash(String raw) { try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8))); } catch (Exception e) { throw new IllegalStateException(e); } }
}
