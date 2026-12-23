package com.verdantia.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "missions")
public class Mission {
    @Id
    @Column(length = 40)
    private String id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "world_id", nullable = false)
    private World world;

    @Column(name = "mission_order", nullable = false)
    private int order;

    @Column(nullable = false, length = 140)
    private String title;

    @Column(name = "short_description", nullable = false, length = 255)
    private String shortDescription;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String instructions;

    @Column(nullable = false, length = 20)
    private String difficulty;

    @Column(name = "xp_reward", nullable = false)
    private int xpReward;

    @Column(name = "eco_impact_points", nullable = false)
    private int ecoImpactPoints = 20;

    @Column(name = "location_label", nullable = false, length = 100)
    private String locationLabel;

    @Column(name = "coord_x", nullable = false)
    private double coordX;

    @Column(name = "coord_y", nullable = false)
    private double coordY;

    @Column(name = "coord_z", nullable = false)
    private double coordZ;

    public Mission() {}

    public Mission(String id, World world, int order, String title, String shortDescription,
                   String instructions, String difficulty, int xpReward, int ecoImpactPoints,
                   String locationLabel, double coordX, double coordY, double coordZ) {
        this.id = id;
        this.world = world;
        this.order = order;
        this.title = title;
        this.shortDescription = shortDescription;
        this.instructions = instructions;
        this.difficulty = difficulty;
        this.xpReward = xpReward;
        this.ecoImpactPoints = ecoImpactPoints;
        this.locationLabel = locationLabel;
        this.coordX = coordX;
        this.coordY = coordY;
        this.coordZ = coordZ;
    }

    public String getId() { return id; }
    public World getWorld() { return world; }
    public int getOrder() { return order; }
    public String getTitle() { return title; }
    public String getShortDescription() { return shortDescription; }
    public String getInstructions() { return instructions; }
    public String getDifficulty() { return difficulty; }
    public int getXpReward() { return xpReward; }
    public int getEcoImpactPoints() { return ecoImpactPoints; }
    public String getLocationLabel() { return locationLabel; }
    public double getCoordX() { return coordX; }
    public double getCoordY() { return coordY; }
    public double getCoordZ() { return coordZ; }
}
