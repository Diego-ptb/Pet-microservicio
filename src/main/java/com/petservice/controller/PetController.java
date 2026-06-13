package com.petservice.controller;

import com.petservice.dto.CreatePetRequest;
import com.petservice.dto.PetResponse;
import com.petservice.dto.UpdatePetRequest;
import com.petservice.entity.Pet;
import com.petservice.service.PetService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/pets")
public class PetController {

    @Autowired
    private PetService petService;

    @PostMapping
    public ResponseEntity<Pet> createPet(@Valid @RequestBody CreatePetRequest request, Authentication authentication) {
        UUID ownerId = UUID.fromString(authentication.getName());
        Pet pet = petService.createPet(request, ownerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(pet);
    }

    @GetMapping("/me")
    public ResponseEntity<List<PetResponse>> getMyPets(Authentication authentication) {
        UUID ownerId = UUID.fromString(authentication.getName());
        List<PetResponse> pets = petService.getPetsByOwner(ownerId);
        return ResponseEntity.ok(pets);
    }

    @GetMapping("/lost")
    public ResponseEntity<List<PetResponse>> getLostPets() {
        List<PetResponse> pets = petService.getLostPets();
        return ResponseEntity.ok(pets);
    }

    @GetMapping("/adoptable")
    public ResponseEntity<List<PetResponse>> getAdoptablePets() {
        List<PetResponse> pets = petService.getAdoptablePets();
        return ResponseEntity.ok(pets);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Pet> updatePet(@PathVariable UUID id, @Valid @RequestBody UpdatePetRequest request,
            Authentication authentication) {
        UUID ownerId = UUID.fromString(authentication.getName());
        Pet pet = petService.updatePet(id, ownerId, request);
        return ResponseEntity.ok(pet);
    }

    @PutMapping("/{id}/found")
    public ResponseEntity<Pet> markAsFound(@PathVariable UUID id, Authentication authentication) {
        UUID ownerId = UUID.fromString(authentication.getName());
        Pet pet = petService.markAsFound(id, ownerId);
        return ResponseEntity.ok(pet);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePet(@PathVariable UUID id, Authentication authentication) {
        UUID ownerId = UUID.fromString(authentication.getName());
        petService.deletePet(id, ownerId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PetResponse> getPetById(@PathVariable UUID id) {
        PetResponse pet = petService.getPetById(id);
        return ResponseEntity.ok(pet);
    }
}