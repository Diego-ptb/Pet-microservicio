package com.petservice.service;

import com.petservice.dto.CreatePetPublicationRequest;
import com.petservice.dto.PetPublicationResponse;
import com.petservice.entity.PetPublication;
import com.petservice.entity.PetType;
import com.petservice.repository.PetPublicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PetPublicationServiceTest {

    @Mock
    private PetPublicationRepository publicationRepository;

    @InjectMocks
    private PetPublicationService publicationService;

    private UUID ownerId;
    private UUID publicationId;
    private PetPublication publication;

    @BeforeEach
    void setUp() {
        ownerId = UUID.randomUUID();
        publicationId = UUID.randomUUID();

        publication = new PetPublication();
        publication.setId(publicationId);
        publication.setName("Firulais");
        publication.setType(PetType.DOG);
        publication.setAge(3);
        publication.setDescription("Perro amigable, color café");
        publication.setImageUrl("https://example.com/firulais.jpg");
        publication.setContactInfo("+56912345678");
        publication.setBreed("Golden Retriever");
        publication.setOwnerId(ownerId);
        publication.setLatitude(-33.45);
        publication.setLongitude(-70.67);
        publication.setActive(true);
        publication.setCreatedAt(LocalDateTime.now());
        publication.setExpiresAt(LocalDateTime.now().plusDays(14));
    }

    // --- create ---

    @Test
    void create_success_returnsResponse() {
        CreatePetPublicationRequest request = new CreatePetPublicationRequest();
        request.setName("Firulais");
        request.setType(PetType.DOG);
        request.setAge(3);
        request.setDescription("Perro amigable");
        request.setBreed("Golden Retriever");
        request.setContactInfo("+56912345678");
        request.setLatitude(-33.45);
        request.setLongitude(-70.67);

        when(publicationRepository.save(any(PetPublication.class))).thenReturn(publication);

        PetPublicationResponse response = publicationService.create(request, ownerId);

        assertThat(response.getName()).isEqualTo("Firulais");
        assertThat(response.getType()).isEqualTo(PetType.DOG);
        assertThat(response.getOwnerId()).isEqualTo(ownerId);
        assertThat(response.getLatitude()).isEqualTo(-33.45);
        assertThat(response.getBreed()).isEqualTo("Golden Retriever");
        verify(publicationRepository).save(any(PetPublication.class));
    }

    @Test
    void create_setsOwnerIdFromParameter() {
        CreatePetPublicationRequest request = new CreatePetPublicationRequest();
        request.setName("Luna");
        request.setType(PetType.CAT);
        request.setLatitude(-33.45);
        request.setLongitude(-70.67);

        when(publicationRepository.save(any(PetPublication.class))).thenReturn(publication);

        ArgumentCaptor<PetPublication> captor = ArgumentCaptor.forClass(PetPublication.class);
        publicationService.create(request, ownerId);

        verify(publicationRepository).save(captor.capture());
        assertThat(captor.getValue().getOwnerId()).isEqualTo(ownerId);
    }

    @Test
    void create_withBreed_savesBreed() {
        CreatePetPublicationRequest request = new CreatePetPublicationRequest();
        request.setName("Max");
        request.setType(PetType.DOG);
        request.setBreed("Labrador");
        request.setLatitude(-33.45);
        request.setLongitude(-70.67);

        when(publicationRepository.save(any(PetPublication.class))).thenReturn(publication);

        ArgumentCaptor<PetPublication> captor = ArgumentCaptor.forClass(PetPublication.class);
        publicationService.create(request, ownerId);

        verify(publicationRepository).save(captor.capture());
        assertThat(captor.getValue().getBreed()).isEqualTo("Labrador");
    }

    // --- getActive ---

    @Test
    void getActive_returnsActivePublications() {
        when(publicationRepository.findByActiveTrueAndExpiresAtAfterOrderByCreatedAtDesc(any(LocalDateTime.class)))
                .thenReturn(List.of(publication));

        List<PetPublicationResponse> result = publicationService.getActive();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Firulais");
        assertThat(result.get(0).isActive()).isTrue();
    }

    @Test
    void getActive_noActivePublications_returnsEmptyList() {
        when(publicationRepository.findByActiveTrueAndExpiresAtAfterOrderByCreatedAtDesc(any(LocalDateTime.class)))
                .thenReturn(List.of());

        List<PetPublicationResponse> result = publicationService.getActive();

        assertThat(result).isEmpty();
    }

    // --- getByOwner ---

    @Test
    void getByOwner_returnsList() {
        when(publicationRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId))
                .thenReturn(List.of(publication));

        List<PetPublicationResponse> result = publicationService.getByOwner(ownerId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getOwnerId()).isEqualTo(ownerId);
    }

    @Test
    void getByOwner_noPublications_returnsEmptyList() {
        when(publicationRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId))
                .thenReturn(List.of());

        List<PetPublicationResponse> result = publicationService.getByOwner(ownerId);

        assertThat(result).isEmpty();
    }

    // --- getById ---

    @Test
    void getById_found_returnsResponse() {
        when(publicationRepository.findById(publicationId)).thenReturn(Optional.of(publication));

        PetPublicationResponse response = publicationService.getById(publicationId);

        assertThat(response.getId()).isEqualTo(publicationId);
        assertThat(response.getName()).isEqualTo("Firulais");
    }

    @Test
    void getById_notFound_throwsException() {
        when(publicationRepository.findById(publicationId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> publicationService.getById(publicationId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Publication not found");
    }

    // --- delete ---

    @Test
    void delete_success_callsRepositoryDelete() {
        when(publicationRepository.findByIdAndOwnerId(publicationId, ownerId))
                .thenReturn(Optional.of(publication));

        publicationService.delete(publicationId, ownerId);

        verify(publicationRepository).delete(publication);
    }

    @Test
    void delete_notOwner_throwsException() {
        when(publicationRepository.findByIdAndOwnerId(publicationId, ownerId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> publicationService.delete(publicationId, ownerId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Publication not found or access denied");

        verify(publicationRepository, never()).delete(any());
    }
}
