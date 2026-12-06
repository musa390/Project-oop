package com.luxeperfume.auth.entity;
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;
@Entity @Table(name = "users")
public class UserAccount {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 80) private String username;
    @Column(nullable = false, unique = true, length = 160) private String email;
    @Column(name = "password_hash", nullable = false, length = 255) private String passwordHash;
    @Column(name = "first_name", nullable = false, length = 80) private String firstName;
    @Column(name = "last_name", length = 80) private String lastName;
    @Column(length = 30) private String phone;
    @Column(nullable = false) private boolean active = true;
    @ManyToMany(fetch = FetchType.EAGER) @JoinTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id")) private Set<Role> roles = new HashSet<>();
    protected UserAccount() {}
    public UserAccount(String username, String email, String passwordHash, String firstName) { this.username = username; this.email = email; this.passwordHash = passwordHash; this.firstName = firstName; }
    public Long getId() { return id; } public String getUsername() { return username; } public String getEmail() { return email; } public String getPasswordHash() { return passwordHash; } public String getFirstName() { return firstName; } public String getLastName() { return lastName; } public String getPhone() { return phone; } public boolean isActive() { return active; } public Set<Role> getRoles() { return roles; }
    public void setPhone(String phone) { this.phone = phone; } public void setFirstName(String firstName) { this.firstName = firstName; } public void setLastName(String lastName) { this.lastName = lastName; } public void setActive(boolean active) { this.active = active; }
}
