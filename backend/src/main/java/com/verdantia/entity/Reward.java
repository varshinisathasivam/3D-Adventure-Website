package com.verdantia.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "rewards")
public class Reward {
    @Id
    @Column(length = 50)
    private String id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(name = "xp_bonus", nullable = false)
    private int xpBonus;

    @Column(name = "requirement_type", nullable = false, length = 40)
    private String requirementType;

    @Column(name = "requirement_value", nullable = false)
    private int requirementValue;

    public Reward() {}

    public Reward(String id, String title, String description, int xpBonus,
                  String requirementType, int requirementValue) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.xpBonus = xpBonus;
        this.requirementType = requirementType;
        this.requirementValue = requirementValue;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getXpBonus() { return xpBonus; }
    public String getRequirementType() { return requirementType; }
    public int getRequirementValue() { return requirementValue; }
}
