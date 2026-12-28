package com.studio24mm.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.studio24mm.enums.RoleType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Entity
@Table(name = "users", uniqueConstraints = {
    @UniqueConstraint(name = "uk_users_email", columnNames = "email"),
    @UniqueConstraint(name = "uk_users_phone", columnNames = "phone")
})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "avatar_url", length = 2048)
    private String avatarUrl;

    @Column(length = 32)
    private String gender;

    private LocalDate dob;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(nullable = false, length = 16)
    private String phone;

    @Column(length = 500)
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private RoleType role;

    @JsonIgnore
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private boolean enabled;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected User() {
    }

    public static User createAccount(
            String fullName,
            String gender,
            LocalDate dob,
            String email,
            String phone,
            String address,
            String passwordHash,
            RoleType role) {
        User user = new User();
        user.fullName = fullName;
        user.gender = gender;
        user.dob = dob;
        user.email = email;
        user.phone = phone;
        user.address = address;
        user.role = role;
        user.passwordHash = passwordHash;
        user.enabled = true;
        return user;
    }

    public void updateProfile(
            String fullName, String gender, LocalDate dob, String address) {
        this.fullName = fullName.strip();
        this.gender = gender;
        this.dob = dob;
        this.address = address;
    }

    public void updateAvatar(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public void updateStatus(boolean enabled) {
        this.enabled = enabled;
    }
}
