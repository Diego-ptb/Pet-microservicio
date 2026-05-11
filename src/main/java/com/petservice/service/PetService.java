package com.petservice.service;

import com.petservice.dto.CreatePetRequest;
import com.petservice.dto.PetResponse;
import com.petservice.dto.UpdatePetRequest;
import com.petservice.entity.Pet;
import com.petservice.repository.PetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PetService {

    private static final Logger logger = LoggerFactory.getLogger(PetService.class);

    @Autowired
    private PetRepository petRepository;

    @Transactional
    public Pet createPet(CreatePetRequest request, UUID ownerId) {
        Pet pet = new Pet();
        pet.setName(request.getName());
        pet.setType(request.getType());
        pet.setAge(request.getAge());
        pet.setDescription(request.getDescription());
        pet.setImageUrl(request.getImageUrl());
        pet.setOwnerId(ownerId);
        pet.setLost(request.getLost() != null ? request.getLost() : true);
        pet.setLatitude(request.getLatitude());
        pet.setLongitude(request.getLongitude());

        try {
            Pet savedPet = petRepository.save(pet);
            logger.info("Pet created: {}", savedPet.getId());
            return savedPet;
        } catch (Exception ex) {
            logger.error("Error saving pet", ex);
            throw ex;
        }
    }

    public List<PetResponse> getPetsByOwner(UUID ownerId) {
        List<Pet> pets = petRepository.findByOwnerId(ownerId);
        return pets.stream()
                .map(pet -> new PetResponse(pet.getId(), pet.getName(), pet.getType(), pet.getAge(),
                        pet.getDescription(), pet.getOwnerId(), pet.getImageUrl(), pet.isLost(),
                        pet.getLatitude(), pet.getLongitude()))
                .collect(Collectors.toList());
    }

    public List<PetResponse> getLostPets() {
        List<Pet> pets = petRepository.findByLost(true);
        return pets.stream()
                .map(pet -> new PetResponse(pet.getId(), pet.getName(), pet.getType(), pet.getAge(),
                        pet.getDescription(), pet.getOwnerId(), pet.getImageUrl(), pet.isLost(),
                        pet.getLatitude(), pet.getLongitude()))
                .collect(Collectors.toList());
    }

    public Pet updatePet(UUID petId, UUID ownerId, UpdatePetRequest request) {
        Optional<Pet> optionalPet = petRepository.findByIdAndOwnerId(petId, ownerId);
        if (optionalPet.isEmpty()) {
            throw new RuntimeException("Pet not found or access denied");
        }
        Pet pet = optionalPet.get();
        if (request.getName() != null)
            pet.setName(request.getName());
        if (request.getType() != null)
            pet.setType(request.getType());
        if (request.getAge() != null)
            pet.setAge(request.getAge());
        if (request.getDescription() != null)
            pet.setDescription(request.getDescription());
        if (request.getImageUrl() != null)
            pet.setImageUrl(request.getImageUrl());
        if (request.getLost() != null)
            pet.setLost(request.getLost());
        if (request.getLatitude() != null)
            pet.setLatitude(request.getLatitude());
        if (request.getLongitude() != null)
            pet.setLongitude(request.getLongitude());

        Pet updatedPet = petRepository.save(pet);
        logger.info("Pet updated: {}", updatedPet.getId());
        return updatedPet;
    }

    public Pet markAsFound(UUID petId, UUID ownerId) {
        Optional<Pet> optionalPet = petRepository.findByIdAndOwnerId(petId, ownerId);
        if (optionalPet.isEmpty()) {
            throw new RuntimeException("Pet not found or access denied");
        }
        Pet pet = optionalPet.get();
        pet.setLost(false);
        Pet updatedPet = petRepository.save(pet);
        logger.info("Pet marked as found: {}", updatedPet.getId());
        return updatedPet;
    }

    public void deletePet(UUID petId, UUID ownerId) {
        Optional<Pet> optionalPet = petRepository.findByIdAndOwnerId(petId, ownerId);
        if (optionalPet.isEmpty()) {
            throw new RuntimeException("Pet not found or access denied");
        }
        petRepository.delete(optionalPet.get());
        logger.info("Pet deleted: {}", petId);
    }

    public PetResponse getPetById(UUID id) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pet not found"));
        if (!pet.isLost()) {
            throw new RuntimeException("Pet not found or not lost");
        }
        return new PetResponse(
                pet.getId(),
                pet.getName(),
                pet.getType(),
                pet.getAge(),
                pet.getDescription(),
                pet.getOwnerId(),
                pet.getImageUrl(),
                pet.isLost(),
                pet.getLatitude(),
                pet.getLongitude());
    }
}