package com.verdantia.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "badges")
public class Badge {
    @Id
    @Column(length = 50)
    private String id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(nullable = false, length = 40)
    private String icon;

    @Column(nullable = false, length = 30)
    private String category;

    @Column(name = "requirement_text", nullable = false, length = 160)
    private String requirementText;

    @Column(nullable = false, length = 16)
    private String color;

    public Badge() {}

    public Badge(String id, String title, String description, String icon,
                 String category, String requirementText, String color) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.icon = icon;
        this.category = category;
        this.requirementText = requirementText;
        this.color = color;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getIcon() { return icon; }
    public String getCategory() { return category; }
    public String getRequirementText() { return requirementText; }
    public String getColor() { return color; }
}
