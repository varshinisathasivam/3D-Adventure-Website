package com.verdantia.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "user_rewards", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "reward_id"}))
public class UserReward {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "reward_id", nullable = false)
    private Reward reward;

    @Column(name = "earned_at", nullable = false)
    private Instant earnedAt = Instant.now();

    public UserReward() {}

    public UserReward(User user, Reward reward) {
        this.user = user;
        this.reward = reward;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Reward getReward() { return reward; }
    public Instant getEarnedAt() { return earnedAt; }
}
