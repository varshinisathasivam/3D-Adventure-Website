package com.verdantia.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "user_profiles")
public class UserProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false, length = 80)
    private String username;

    @Column(length = 255)
    private String bio;

    @Column(name = "selected_world", nullable = false, length = 40)
    private String selectedWorld = "forest";

    @Column(name = "avatar_saved", nullable = false)
    private boolean avatarSaved = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @PreUpdate
    public void preUpdate() { this.updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getSelectedWorld() { return selectedWorld; }
    public void setSelectedWorld(String selectedWorld) { this.selectedWorld = selectedWorld; }
    public boolean isAvatarSaved() { return avatarSaved; }
    public void setAvatarSaved(boolean avatarSaved) { this.avatarSaved = avatarSaved; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
