package com.verdantia.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "activity_logs")
public class ActivityLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 30)
    private String type;

    @Column(nullable = false, length = 140)
    private String title;

    @Column(nullable = false, length = 255)
    private String detail;

    @Column(name = "xp_earned")
    private Integer xpEarned;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public ActivityLog() {}

    public ActivityLog(User user, String type, String title, String detail, Integer xpEarned) {
        this.user = user;
        this.type = type;
        this.title = title;
        this.detail = detail;
        this.xpEarned = xpEarned;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getType() { return type; }
    public String getTitle() { return title; }
    public String getDetail() { return detail; }
    public Integer getXpEarned() { return xpEarned; }
    public Instant getCreatedAt() { return createdAt; }
}
