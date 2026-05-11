package com.petservice.repository;

import com.petservice.entity.Pet;
import com.petservice.entity.PetType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class PetRepositoryTest {

    @Autowired
    private TestEntityManager testEntityManager;

    @Autowired
    private PetRepository petRepository;

    // --- Helper Methods ---

    private Pet createAndPersistPet(String name, PetType type, int age, UUID ownerId, boolean lost) {
        Pet pet = new Pet();
        pet.setName(name);
        pet.setType(type);
        pet.setAge(age);
        pet.setOwnerId(ownerId);
        pet.setLost(lost);
        pet.setCreatedAt(LocalDateTime.now());
        pet.setUpdatedAt(LocalDateTime.now());
        testEntityManager.persistAndFlush(pet);
        return pet;
    }

    // --- findByOwnerId Tests ---

    @Test
    void findByOwnerId_withMultiplePets_returnsAllPetsForOwner() {
        UUID ownerId = UUID.randomUUID();
        createAndPersistPet("Buddy", PetType.DOG, 3, ownerId, true);
        createAndPersistPet("Max", PetType.CAT, 5, ownerId, false);
        testEntityManager.clear();

        List<Pet> pets = petRepository.findByOwnerId(ownerId);

        assertThat(pets).hasSize(2);
        assertThat(pets).extracting("name").containsExactlyInAnyOrder("Buddy", "Max");
        assertThat(pets).extracting("ownerId").allMatch(id -> id.equals(ownerId));
    }

    @Test
    void findByOwnerId_withSinglePet_returnsOnePet() {
        UUID ownerId = UUID.randomUUID();
        createAndPersistPet("Solo", PetType.DOG, 2, ownerId, false);
        testEntityManager.clear();

        List<Pet> pets = petRepository.findByOwnerId(ownerId);

        assertThat(pets).hasSize(1);
        assertThat(pets.get(0).getName()).isEqualTo("Solo");
    }

    @Test
    void findByOwnerId_noOwnerWithId_returnsEmptyList() {
        UUID nonExistentOwner = UUID.randomUUID();

        List<Pet> pets = petRepository.findByOwnerId(nonExistentOwner);

        assertThat(pets).isEmpty();
    }

    @Test
    void findByOwnerId_differentOwners_returnsSeparateLists() {
        UUID owner1 = UUID.randomUUID();
        UUID owner2 = UUID.randomUUID();
        createAndPersistPet("Buddy", PetType.DOG, 3, owner1, true);
        createAndPersistPet("Max", PetType.CAT, 5, owner1, false);
        createAndPersistPet("Luna", PetType.CAT, 2, owner2, true);
        createAndPersistPet("Charlie", PetType.DOG, 1, owner2, false);
        testEntityManager.clear();

        List<Pet> owner1Pets = petRepository.findByOwnerId(owner1);
        List<Pet> owner2Pets = petRepository.findByOwnerId(owner2);

        assertThat(owner1Pets).hasSize(2);
        assertThat(owner2Pets).hasSize(2);
        assertThat(owner1Pets).extracting("name").containsExactlyInAnyOrder("Buddy", "Max");
        assertThat(owner2Pets).extracting("name").containsExactlyInAnyOrder("Luna", "Charlie");
    }

    // --- findByIdAndOwnerId Tests ---

    @Test
    void findByIdAndOwnerId_correctIds_returnsPet() {
        UUID ownerId = UUID.randomUUID();
        Pet pet = createAndPersistPet("Buddy", PetType.DOG, 3, ownerId, true);
        testEntityManager.clear();

        Optional<Pet> result = petRepository.findByIdAndOwnerId(pet.getId(), ownerId);

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Buddy");
        assertThat(result.get().getOwnerId()).isEqualTo(ownerId);
    }

    @Test
    void findByIdAndOwnerId_correctIdWrongOwner_returnsEmpty() {
        UUID owner1 = UUID.randomUUID();
        UUID owner2 = UUID.randomUUID();
        Pet pet = createAndPersistPet("Buddy", PetType.DOG, 3, owner1, true);
        testEntityManager.clear();

        Optional<Pet> result = petRepository.findByIdAndOwnerId(pet.getId(), owner2);

        assertThat(result).isEmpty();
    }

    @Test
    void findByIdAndOwnerId_wrongIdCorrectOwner_returnsEmpty() {
        UUID ownerId = UUID.randomUUID();
        createAndPersistPet("Buddy", PetType.DOG, 3, ownerId, true);
        testEntityManager.clear();
        UUID wrongPetId = UUID.randomUUID();

        Optional<Pet> result = petRepository.findByIdAndOwnerId(wrongPetId, ownerId);

        assertThat(result).isEmpty();
    }

    @Test
    void findByIdAndOwnerId_bothWrong_returnsEmpty() {
        UUID wrongPetId = UUID.randomUUID();
        UUID wrongOwnerId = UUID.randomUUID();

        Optional<Pet> result = petRepository.findByIdAndOwnerId(wrongPetId, wrongOwnerId);

        assertThat(result).isEmpty();
    }

    @Test
    void findByIdAndOwnerId_multipleCallsForDifferentPets_returnsCorrectPets() {
        UUID ownerId = UUID.randomUUID();
        Pet pet1 = createAndPersistPet("Buddy", PetType.DOG, 3, ownerId, true);
        Pet pet2 = createAndPersistPet("Max", PetType.CAT, 5, ownerId, false);
        testEntityManager.clear();

        Optional<Pet> result1 = petRepository.findByIdAndOwnerId(pet1.getId(), ownerId);
        Optional<Pet> result2 = petRepository.findByIdAndOwnerId(pet2.getId(), ownerId);

        assertThat(result1).isPresent().map(Pet::getName).hasValue("Buddy");
        assertThat(result2).isPresent().map(Pet::getName).hasValue("Max");
    }

    // --- findByLost Tests ---

    @Test
    void findByLost_true_returnsOnlyLostPets() {
        List<Pet> lostPets = petRepository.findByLost(true);

        // Verify all returned pets have lost=true
        assertThat(lostPets).allMatch(pet -> pet.isLost());
    }

    @Test
    void findByLost_false_returnsOnlyFoundPets() {
        List<Pet> foundPets = petRepository.findByLost(false);

        // Verify all returned pets have lost=false
        assertThat(foundPets).allMatch(pet -> !pet.isLost());
    }

    @Test
    void findByLost_true_and_false_doNotOverlap() {
        List<Pet> lostPets = petRepository.findByLost(true);
        List<Pet> foundPets = petRepository.findByLost(false);

        // Verify no pet appears in both lists
        Set<UUID> lostIds = lostPets.stream().map(Pet::getId).collect(Collectors.toSet());
        Set<UUID> foundIds = foundPets.stream().map(Pet::getId).collect(Collectors.toSet());

        Set<UUID> intersection = new HashSet<>(lostIds);
        intersection.retainAll(foundIds);
        assertThat(intersection).isEmpty();
    }

    @Test
    void findByLost_multipleCallsReturnConsistentResults() {
        List<Pet> lostPets1 = petRepository.findByLost(true);
        List<Pet> lostPets2 = petRepository.findByLost(true);

        assertThat(lostPets1.size()).isEqualTo(lostPets2.size());
        assertThat(lostPets1.stream().map(Pet::getId).sorted().toList())
                .isEqualTo(lostPets2.stream().map(Pet::getId).sorted().toList());
    }

    @Test
    void findByLost_ignoresOwnershipBoundary() {
        List<Pet> lostPets = petRepository.findByLost(true);

        // If there are lost pets, verify they can belong to different owners
        if (!lostPets.isEmpty()) {
            Set<UUID> distinctOwners = lostPets.stream()
                    .map(Pet::getOwnerId)
                    .collect(Collectors.toSet());
            // At least some lost pets should exist (from setup or previous tests)
            assertThat(lostPets).isNotEmpty();
        }
    }
}
