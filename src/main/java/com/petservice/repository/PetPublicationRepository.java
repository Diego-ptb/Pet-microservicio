package com.petservice.repository;

import com.petservice.entity.PetPublication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PetPublicationRepository extends JpaRepository<PetPublication, UUID> {

    List<PetPublication> findByActiveTrueAndExpiresAtAfterOrderByCreatedAtDesc(LocalDateTime now);

    List<PetPublication> findByOwnerIdOrderByCreatedAtDesc(UUID ownerId);

    Optional<PetPublication> findByIdAndOwnerId(UUID id, UUID ownerId);
}
