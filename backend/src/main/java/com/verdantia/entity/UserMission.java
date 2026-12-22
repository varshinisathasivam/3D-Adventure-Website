package com.verdantia.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "user_missions", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "mission_id"}))
public class UserMission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "mission_id", nullable = false)
    private Mission mission;

    @Column(nullable = false)
    private int score;

    @Column(name = "total_questions", nullable = false)
    private int totalQuestions;

    @Column(name = "xp_awarded", nullable = false)
    private int xpAwarded;

    @Column(name = "completed_at", nullable = false)
    private Instant completedAt = Instant.now();

    public UserMission() {}

    public UserMission(User user, Mission mission, int score, int totalQuestions, int xpAwarded) {
        this.user = user;
        this.mission = mission;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.xpAwarded = xpAwarded;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Mission getMission() { return mission; }
    public int getScore() { return score; }
    public int getTotalQuestions() { return totalQuestions; }
    public int getXpAwarded() { return xpAwarded; }
    public Instant getCompletedAt() { return completedAt; }
}
