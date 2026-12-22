package com.verdantia.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "avatars")
public class Avatar {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "character_type", nullable = false, length = 32)
    private String characterType = "ranger";

    @Column(name = "outfit_color", nullable = false, length = 16)
    private String outfitColor = "#10b981";

    @Column(name = "hair_color", nullable = false, length = 16)
    private String hairColor = "#1e293b";

    @Column(name = "skin_tone", nullable = false, length = 16)
    private String skinTone = "#f1c27d";

    @Column(nullable = false, length = 32)
    private String hairstyle = "short";

    @Column(nullable = false, length = 32)
    private String accessory = "leaf-crown";

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @PreUpdate
    public void preUpdate() { this.updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getCharacterType() { return characterType; }
    public void setCharacterType(String characterType) { this.characterType = characterType; }
    public String getOutfitColor() { return outfitColor; }
    public void setOutfitColor(String outfitColor) { this.outfitColor = outfitColor; }
    public String getHairColor() { return hairColor; }
    public void setHairColor(String hairColor) { this.hairColor = hairColor; }
    public String getSkinTone() { return skinTone; }
    public void setSkinTone(String skinTone) { this.skinTone = skinTone; }
    public String getHairstyle() { return hairstyle; }
    public void setHairstyle(String hairstyle) { this.hairstyle = hairstyle; }
    public String getAccessory() { return accessory; }
    public void setAccessory(String accessory) { this.accessory = accessory; }
}
