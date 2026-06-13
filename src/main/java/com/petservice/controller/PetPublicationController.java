package com.petservice.controller;

import com.petservice.dto.CreatePetPublicationRequest;
import com.petservice.dto.PetPublicationResponse;
import com.petservice.service.PetPublicationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/publications")
public class PetPublicationController {

    @Autowired
    private PetPublicationService publicationService;

    @PostMapping
    public ResponseEntity<PetPublicationResponse> create(
            @Valid @RequestBody CreatePetPublicationRequest request,
            Authentication authentication) {
        UUID ownerId = UUID.fromString(authentication.getName());
        PetPublicationResponse response = publicationService.create(request, ownerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/active")
    public ResponseEntity<List<PetPublicationResponse>> getActive() {
        return ResponseEntity.ok(publicationService.getActive());
    }

    @GetMapping("/me")
    public ResponseEntity<List<PetPublicationResponse>> getMine(Authentication authentication) {
        UUID ownerId = UUID.fromString(authentication.getName());
        return ResponseEntity.ok(publicationService.getByOwner(ownerId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PetPublicationResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(publicationService.getById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, Authentication authentication) {
        UUID ownerId = UUID.fromString(authentication.getName());
        publicationService.delete(id, ownerId);
        return ResponseEntity.noContent().build();
    }
}
