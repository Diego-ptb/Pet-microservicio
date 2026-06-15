package com.petservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petservice.config.SecurityConfig;
import com.petservice.dto.CreatePetRequest;
import com.petservice.dto.PetResponse;
import com.petservice.dto.UpdatePetRequest;
import com.petservice.entity.Pet;
import com.petservice.entity.PetType;
import com.petservice.security.JwtAuthenticationFilter;
import com.petservice.service.PetService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PetController.class)
@Import(SecurityConfig.class)
class PetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PetService petService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private static final String OWNER_ID = "550e8400-e29b-41d4-a716-446655440000";
    private static final UUID OWNER_UUID = UUID.fromString(OWNER_ID);
    private static final UUID PET_ID = UUID.fromString("660e8400-e29b-41d4-a716-446655440001");

    @BeforeEach
    void setUp() throws Exception {
        // Pass all requests through without JWT validation
        doAnswer(inv -> {
            FilterChain chain = inv.getArgument(2);
            chain.doFilter(inv.getArgument(0), inv.getArgument(1));
            return null;
        }).when(jwtAuthenticationFilter).doFilter(
                any(ServletRequest.class), any(ServletResponse.class), any(FilterChain.class));
    }

    private Pet buildPet() {
        Pet pet = new Pet();
        pet.setId(PET_ID);
        pet.setName("Buddy");
        pet.setType(PetType.DOG);
        pet.setAge(3);
        pet.setOwnerId(OWNER_UUID);
        pet.setLost(true);
        return pet;
    }

    private PetResponse buildPetResponse() {
        return new PetResponse(PET_ID, "Buddy", PetType.DOG, 3, "A friendly dog",
                OWNER_UUID, null, null, true, null, null);
    }

    // --- POST /pets ---

    @Test
    @WithMockUser(username = OWNER_ID)
    void createPet_validRequest_returnsCreated() throws Exception {
        CreatePetRequest request = new CreatePetRequest();
        request.setName("Buddy");
        request.setType(PetType.DOG);
        request.setAge(3);

        when(petService.createPet(any(CreatePetRequest.class), eq(OWNER_UUID))).thenReturn(buildPet());

        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Buddy"))
                .andExpect(jsonPath("$.type").value("DOG"));
    }

    @Test
    @WithMockUser(username = OWNER_ID)
    void createPet_missingRequiredFields_returnsBadRequest() throws Exception {
        CreatePetRequest request = new CreatePetRequest();
        // name, type, age all missing

        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createPet_unauthenticated_returnsForbidden() throws Exception {
        CreatePetRequest request = new CreatePetRequest();
        request.setName("Buddy");
        request.setType(PetType.DOG);
        request.setAge(3);

        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    // --- GET /pets/me ---

    @Test
    @WithMockUser(username = OWNER_ID)
    void getMyPets_returnsList() throws Exception {
        when(petService.getPetsByOwner(OWNER_UUID)).thenReturn(List.of(buildPetResponse()));

        mockMvc.perform(get("/pets/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Buddy"))
                .andExpect(jsonPath("$[0].lost").value(true));
    }

    @Test
    @WithMockUser(username = OWNER_ID)
    void getMyPets_empty_returnsEmptyList() throws Exception {
        when(petService.getPetsByOwner(OWNER_UUID)).thenReturn(List.of());

        mockMvc.perform(get("/pets/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    // --- GET /pets/lost ---

    @Test
    void getLostPets_publicEndpoint_returnsList() throws Exception {
        when(petService.getLostPets()).thenReturn(List.of(buildPetResponse()));

        mockMvc.perform(get("/pets/lost"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lost").value(true));
    }

    // --- PUT /pets/{id} ---

    @Test
    @WithMockUser(username = OWNER_ID)
    void updatePet_validRequest_returnsOk() throws Exception {
        UpdatePetRequest request = new UpdatePetRequest();
        request.setName("Max");

        when(petService.updatePet(eq(PET_ID), eq(OWNER_UUID), any(UpdatePetRequest.class))).thenReturn(buildPet());

        mockMvc.perform(put("/pets/" + PET_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(PET_ID.toString()));
    }

    // --- PUT /pets/{id}/found ---

    @Test
    @WithMockUser(username = OWNER_ID)
    void markAsFound_returnsUpdatedPet() throws Exception {
        Pet found = buildPet();
        found.setLost(false);

        when(petService.markAsFound(PET_ID, OWNER_UUID)).thenReturn(found);

        mockMvc.perform(put("/pets/" + PET_ID + "/found"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lost").value(false));
    }

    // --- DELETE /pets/{id} ---

    @Test
    @WithMockUser(username = OWNER_ID)
    void deletePet_returnsNoContent() throws Exception {
        doNothing().when(petService).deletePet(PET_ID, OWNER_UUID);

        mockMvc.perform(delete("/pets/" + PET_ID))
                .andExpect(status().isNoContent());
    }

    @Test
    void deletePet_unauthenticated_returnsForbidden() throws Exception {
        mockMvc.perform(delete("/pets/" + PET_ID))
                .andExpect(status().isForbidden());
    }

    // --- GET /pets/{id} ---

    @Test
    void getPetById_publicEndpoint_returnsPet() throws Exception {
        when(petService.getPetById(PET_ID)).thenReturn(buildPetResponse());

        mockMvc.perform(get("/pets/" + PET_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Buddy"))
                .andExpect(jsonPath("$.id").value(PET_ID.toString()));
    }
}
