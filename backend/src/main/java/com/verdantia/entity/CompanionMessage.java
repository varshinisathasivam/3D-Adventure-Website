package com.verdantia.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "companion_messages")
public class CompanionMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 20)
    private String sender;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String text;

    @Column(name = "action_tip", length = 255)
    private String actionTip;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public CompanionMessage() {}

    public CompanionMessage(User user, String sender, String text, String actionTip) {
        this.user = user;
        this.sender = sender;
        this.text = text;
        this.actionTip = actionTip;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getSender() { return sender; }
    public String getText() { return text; }
    public String getActionTip() { return actionTip; }
    public Instant getCreatedAt() { return createdAt; }
}
