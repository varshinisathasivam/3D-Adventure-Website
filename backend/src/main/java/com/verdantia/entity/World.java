package com.verdantia.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "worlds")
public class World {
    @Id
    @Column(length = 40)
    private String id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 140)
    private String subtitle;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "theme_color", nullable = false, length = 16)
    private String themeColor;

    @Column(name = "accent_color", nullable = false, length = 16)
    private String accentColor;

    @Column(name = "unlock_level", nullable = false)
    private int unlockLevel = 1;

    @Column(name = "environment_focus", nullable = false, length = 255)
    private String environmentFocus;

    public World() {}

    public World(String id, String name, String subtitle, String description,
                 String themeColor, String accentColor, int unlockLevel, String environmentFocus) {
        this.id = id;
        this.name = name;
        this.subtitle = subtitle;
        this.description = description;
        this.themeColor = themeColor;
        this.accentColor = accentColor;
        this.unlockLevel = unlockLevel;
        this.environmentFocus = environmentFocus;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSubtitle() { return subtitle; }
    public String getDescription() { return description; }
    public String getThemeColor() { return themeColor; }
    public String getAccentColor() { return accentColor; }
    public int getUnlockLevel() { return unlockLevel; }
    public String getEnvironmentFocus() { return environmentFocus; }
}
