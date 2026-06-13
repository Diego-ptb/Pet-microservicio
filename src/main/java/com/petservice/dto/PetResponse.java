package com.petservice.dto;

import com.petservice.entity.PetType;
import java.util.UUID;

public class PetResponse {

    private UUID id;
    private String name;
    private PetType type;
    private Integer age;
    private String description;
    private UUID ownerId;
    private String imageUrl;
    private String breed;
    private boolean lost;
    private Double latitude;
    private Double longitude;

    // Constructor
    public PetResponse(UUID id, String name, PetType type, Integer age, String description, UUID ownerId,
            String imageUrl, String breed, boolean lost, Double latitude, Double longitude) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.age = age;
        this.description = description;
        this.ownerId = ownerId;
        this.imageUrl = imageUrl;
        this.breed = breed;
        this.lost = lost;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getters and Setters

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public PetType getType() {
        return type;
    }

    public void setType(PetType type) {
        this.type = type;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(UUID ownerId) {
        this.ownerId = ownerId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public boolean isLost() {
        return lost;
    }

    public void setLost(boolean lost) {
        this.lost = lost;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

}