package com.petservice.repository;

import com.petservice.entity.Pet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PetRepository extends JpaRepository<Pet, UUID> {

    List<Pet> findByOwnerId(UUID ownerId);

    Optional<Pet> findByIdAndOwnerId(UUID id, UUID ownerId);

    List<Pet> findByLost(boolean lost);
}