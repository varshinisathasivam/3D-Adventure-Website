package com.verdantia.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "leaderboard")
public class LeaderboardEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false, length = 80)
    private String username;

    @Column(name = "avatar_color", nullable = false, length = 16)
    private String avatarColor = "#10b981";

    @Column(name = "character_type", nullable = false, length = 32)
    private String characterType = "ranger";

    @Column(nullable = false)
    private int level = 1;

    @Column(name = "weekly_xp", nullable = false)
    private int weeklyXp = 0;

    @Column(name = "overall_xp", nullable = false)
    private int overallXp = 0;

    @Column(name = "missions_completed", nullable = false)
    private int missionsCompleted = 0;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @PreUpdate
    public void preUpdate() { this.updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getAvatarColor() { return avatarColor; }
    public void setAvatarColor(String avatarColor) { this.avatarColor = avatarColor; }
    public String getCharacterType() { return characterType; }
    public void setCharacterType(String characterType) { this.characterType = characterType; }
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
    public int getWeeklyXp() { return weeklyXp; }
    public void setWeeklyXp(int weeklyXp) { this.weeklyXp = weeklyXp; }
    public int getOverallXp() { return overallXp; }
    public void setOverallXp(int overallXp) { this.overallXp = overallXp; }
    public int getMissionsCompleted() { return missionsCompleted; }
    public void setMissionsCompleted(int missionsCompleted) { this.missionsCompleted = missionsCompleted; }
}
