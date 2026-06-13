package com.petservice.service;

import com.petservice.dto.CreatePetPublicationRequest;
import com.petservice.dto.PetPublicationResponse;
import com.petservice.entity.PetPublication;
import com.petservice.repository.PetPublicationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PetPublicationService {

    private static final Logger logger = LoggerFactory.getLogger(PetPublicationService.class);

    @Autowired
    private PetPublicationRepository publicationRepository;

    @Transactional
    public PetPublicationResponse create(CreatePetPublicationRequest request, UUID ownerId) {
        PetPublication pub = new PetPublication();
        pub.setName(request.getName());
        pub.setType(request.getType());
        pub.setAge(request.getAge());
        pub.setDescription(request.getDescription());
        pub.setImageUrl(request.getImageUrl());
        pub.setContactInfo(request.getContactInfo());
        pub.setBreed(request.getBreed());
        pub.setOwnerId(ownerId);
        pub.setLatitude(request.getLatitude());
        pub.setLongitude(request.getLongitude());

        PetPublication saved = publicationRepository.save(pub);
        logger.info("PetPublication created: {}", saved.getId());
        return toResponse(saved);
    }

    public List<PetPublicationResponse> getActive() {
        return publicationRepository
                .findByActiveTrueAndExpiresAtAfterOrderByCreatedAtDesc(LocalDateTime.now())
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<PetPublicationResponse> getByOwner(UUID ownerId) {
        return publicationRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public PetPublicationResponse getById(UUID id) {
        PetPublication pub = publicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Publication not found"));
        return toResponse(pub);
    }

    @Transactional
    public void delete(UUID id, UUID ownerId) {
        PetPublication pub = publicationRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new RuntimeException("Publication not found or access denied"));
        publicationRepository.delete(pub);
        logger.info("PetPublication deleted: {}", id);
    }

    private PetPublicationResponse toResponse(PetPublication pub) {
        return new PetPublicationResponse(
                pub.getId(),
                pub.getName(),
                pub.getType(),
                pub.getAge(),
                pub.getDescription(),
                pub.getImageUrl(),
                pub.getContactInfo(),
                pub.getBreed(),
                pub.getOwnerId(),
                pub.getLatitude(),
                pub.getLongitude(),
                pub.isActive(),
                pub.getCreatedAt(),
                pub.getExpiresAt());
    }
}
