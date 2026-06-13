package com.petservice.dto;

import com.petservice.entity.PetType;
import java.time.LocalDateTime;
import java.util.UUID;

public class PetPublicationResponse {

    private UUID id;
    private String name;
    private PetType type;
    private Integer age;
    private String description;
    private String imageUrl;
    private String contactInfo;
    private String breed;
    private UUID ownerId;
    private Double latitude;
    private Double longitude;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;

    public PetPublicationResponse(UUID id, String name, PetType type, Integer age, String description,
            String imageUrl, String contactInfo, String breed, UUID ownerId, Double latitude, Double longitude,
            boolean active, LocalDateTime createdAt, LocalDateTime expiresAt) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.age = age;
        this.description = description;
        this.imageUrl = imageUrl;
        this.contactInfo = contactInfo;
        this.breed = breed;
        this.ownerId = ownerId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.active = active;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    // Getters

    public UUID getId() { return id; }
    public String getName() { return name; }
    public PetType getType() { return type; }
    public Integer getAge() { return age; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public String getContactInfo() { return contactInfo; }
    public String getBreed() { return breed; }
    public UUID getOwnerId() { return ownerId; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public boolean isActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
}
