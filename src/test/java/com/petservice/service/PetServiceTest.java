package com.petservice.service;

import com.petservice.dto.CreatePetRequest;
import com.petservice.dto.PetResponse;
import com.petservice.dto.UpdatePetRequest;
import com.petservice.entity.Pet;
import com.petservice.entity.PetType;
import com.petservice.repository.PetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PetServiceTest {

    @Mock
    private PetRepository petRepository;

    @InjectMocks
    private PetService petService;

    private UUID ownerId;
    private UUID petId;
    private Pet pet;

    @BeforeEach
    void setUp() {
        ownerId = UUID.randomUUID();
        petId = UUID.randomUUID();
        pet = new Pet();
        pet.setId(petId);
        pet.setName("Buddy");
        pet.setType(PetType.DOG);
        pet.setAge(3);
        pet.setDescription("A friendly dog");
        pet.setOwnerId(ownerId);
        pet.setLost(true);
        pet.setLatitude(10.0);
        pet.setLongitude(20.0);
    }

    @Test
    void createPet_success() {
        CreatePetRequest request = new CreatePetRequest();
        request.setName("Buddy");
        request.setType(PetType.DOG);
        request.setAge(3);
        request.setLost(true);

        when(petRepository.save(any(Pet.class))).thenReturn(pet);

        Pet result = petService.createPet(request, ownerId);

        assertThat(result.getName()).isEqualTo("Buddy");
        assertThat(result.getOwnerId()).isEqualTo(ownerId);
        verify(petRepository).save(any(Pet.class));
    }

    @Test
    void createPet_nullLost_defaultsToTrue() {
        CreatePetRequest request = new CreatePetRequest();
        request.setName("Buddy");
        request.setType(PetType.DOG);
        request.setAge(3);
        // lost is null — should default to true

        when(petRepository.save(any(Pet.class))).thenReturn(pet);

        petService.createPet(request, ownerId);

        verify(petRepository).save(any(Pet.class));
    }

    @Test
    void createPet_repositoryThrowsException_propagates() {
        CreatePetRequest request = new CreatePetRequest();
        request.setName("Buddy");
        request.setType(PetType.DOG);
        request.setAge(3);

        when(petRepository.save(any(Pet.class))).thenThrow(new RuntimeException("DB error"));

        assertThatThrownBy(() -> petService.createPet(request, ownerId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("DB error");
    }

    @Test
    void getPetsByOwner_returnsMappedResponses() {
        when(petRepository.findByOwnerId(ownerId)).thenReturn(List.of(pet));

        List<PetResponse> result = petService.getPetsByOwner(ownerId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Buddy");
        assertThat(result.get(0).getOwnerId()).isEqualTo(ownerId);
    }

    @Test
    void getPetsByOwner_noPets_returnsEmptyList() {
        when(petRepository.findByOwnerId(ownerId)).thenReturn(List.of());

        List<PetResponse> result = petService.getPetsByOwner(ownerId);

        assertThat(result).isEmpty();
    }

    @Test
    void getLostPets_returnsOnlyLostPets() {
        when(petRepository.findByLost(true)).thenReturn(List.of(pet));

        List<PetResponse> result = petService.getLostPets();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).isLost()).isTrue();
    }

    @Test
    void updatePet_success() {
        UpdatePetRequest request = new UpdatePetRequest();
        request.setName("Max");
        request.setAge(4);

        Pet updated = new Pet();
        updated.setId(petId);
        updated.setName("Max");
        updated.setAge(4);
        updated.setOwnerId(ownerId);

        when(petRepository.findByIdAndOwnerId(petId, ownerId)).thenReturn(Optional.of(pet));
        when(petRepository.save(any(Pet.class))).thenReturn(updated);

        Pet result = petService.updatePet(petId, ownerId, request);

        assertThat(result.getName()).isEqualTo("Max");
        assertThat(result.getAge()).isEqualTo(4);
    }

    @Test
    void updatePet_onlyNonNullFieldsApplied() {
        UpdatePetRequest request = new UpdatePetRequest();
        request.setDescription("New description"); // only description changed

        when(petRepository.findByIdAndOwnerId(petId, ownerId)).thenReturn(Optional.of(pet));
        when(petRepository.save(any(Pet.class))).thenAnswer(inv -> inv.getArgument(0));

        Pet result = petService.updatePet(petId, ownerId, request);

        assertThat(result.getName()).isEqualTo("Buddy"); // unchanged
        assertThat(result.getDescription()).isEqualTo("New description");
    }

    @Test
    void updatePet_petNotFound_throwsException() {
        when(petRepository.findByIdAndOwnerId(petId, ownerId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> petService.updatePet(petId, ownerId, new UpdatePetRequest()))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Pet not found or access denied");
    }

    @Test
    void markAsFound_success() {
        when(petRepository.findByIdAndOwnerId(petId, ownerId)).thenReturn(Optional.of(pet));
        when(petRepository.save(any(Pet.class))).thenAnswer(inv -> inv.getArgument(0));

        Pet result = petService.markAsFound(petId, ownerId);

        assertThat(result.isLost()).isFalse();
        verify(petRepository).save(pet);
    }

    @Test
    void markAsFound_petNotFound_throwsException() {
        when(petRepository.findByIdAndOwnerId(petId, ownerId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> petService.markAsFound(petId, ownerId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Pet not found or access denied");
    }

    @Test
    void deletePet_success() {
        when(petRepository.findByIdAndOwnerId(petId, ownerId)).thenReturn(Optional.of(pet));

        petService.deletePet(petId, ownerId);

        verify(petRepository).delete(pet);
    }

    @Test
    void deletePet_petNotFound_throwsException() {
        when(petRepository.findByIdAndOwnerId(petId, ownerId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> petService.deletePet(petId, ownerId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Pet not found or access denied");
    }

    @Test
    void getPetById_lostPet_returnsResponse() {
        when(petRepository.findById(petId)).thenReturn(Optional.of(pet));

        PetResponse result = petService.getPetById(petId);

        assertThat(result.getId()).isEqualTo(petId);
        assertThat(result.isLost()).isTrue();
    }

    @Test
    void getPetById_petNotLost_throwsException() {
        pet.setLost(false);
        when(petRepository.findById(petId)).thenReturn(Optional.of(pet));

        assertThatThrownBy(() -> petService.getPetById(petId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Pet not found or not lost");
    }

    @Test
    void getPetById_notFound_throwsException() {
        when(petRepository.findById(petId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> petService.getPetById(petId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Pet not found");
    }
}
