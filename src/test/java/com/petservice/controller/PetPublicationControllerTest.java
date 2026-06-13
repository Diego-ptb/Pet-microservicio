package com.petservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petservice.config.SecurityConfig;
import com.petservice.dto.CreatePetPublicationRequest;
import com.petservice.dto.PetPublicationResponse;
import com.petservice.entity.PetType;
import com.petservice.security.JwtAuthenticationFilter;
import com.petservice.service.PetPublicationService;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = PetPublicationController.class)
@Import(SecurityConfig.class)
class PetPublicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PetPublicationService publicationService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private static final String OWNER_ID = "550e8400-e29b-41d4-a716-446655440000";
    private static final UUID OWNER_UUID = UUID.fromString(OWNER_ID);
    private static final UUID PUB_ID = UUID.fromString("660e8400-e29b-41d4-a716-446655440001");

    @BeforeEach
    void setUp() throws Exception {
        doAnswer(inv -> {
            FilterChain chain = inv.getArgument(2);
            chain.doFilter(inv.getArgument(0), inv.getArgument(1));
            return null;
        }).when(jwtAuthenticationFilter).doFilter(
                any(ServletRequest.class), any(ServletResponse.class), any(FilterChain.class));
    }

    private PetPublicationResponse buildResponse() {
        return new PetPublicationResponse(
                PUB_ID, "Firulais", PetType.DOG, 3,
                "Perro amigable", "https://example.com/img.jpg", "+56912345678",
                "Golden Retriever", OWNER_UUID, -33.45, -70.67,
                true, LocalDateTime.now(), LocalDateTime.now().plusDays(14));
    }

    // --- POST /publications ---

    @Test
    @WithMockUser(username = OWNER_ID)
    void create_validRequest_returnsCreated() throws Exception {
        CreatePetPublicationRequest request = new CreatePetPublicationRequest();
        request.setName("Firulais");
        request.setType(PetType.DOG);
        request.setLatitude(-33.45);
        request.setLongitude(-70.67);

        when(publicationService.create(any(), eq(OWNER_UUID))).thenReturn(buildResponse());

        mockMvc.perform(post("/publications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Firulais"))
                .andExpect(jsonPath("$.type").value("DOG"))
                .andExpect(jsonPath("$.ownerId").value(OWNER_ID));
    }

    @Test
    @WithMockUser(username = OWNER_ID)
    void create_missingLatitude_returnsBadRequest() throws Exception {
        CreatePetPublicationRequest request = new CreatePetPublicationRequest();
        request.setName("Firulais");
        request.setType(PetType.DOG);
        // latitude and longitude missing

        mockMvc.perform(post("/publications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = OWNER_ID)
    void create_missingName_returnsBadRequest() throws Exception {
        CreatePetPublicationRequest request = new CreatePetPublicationRequest();
        request.setType(PetType.DOG);
        request.setLatitude(-33.45);
        request.setLongitude(-70.67);

        mockMvc.perform(post("/publications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_unauthenticated_returnsForbidden() throws Exception {
        CreatePetPublicationRequest request = new CreatePetPublicationRequest();
        request.setName("Firulais");
        request.setType(PetType.DOG);
        request.setLatitude(-33.45);
        request.setLongitude(-70.67);

        mockMvc.perform(post("/publications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    // --- GET /publications/active ---

    @Test
    void getActive_publicEndpoint_returnsList() throws Exception {
        when(publicationService.getActive()).thenReturn(List.of(buildResponse()));

        mockMvc.perform(get("/publications/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Firulais"))
                .andExpect(jsonPath("$[0].active").value(true));
    }

    @Test
    void getActive_emptyList_returnsEmptyArray() throws Exception {
        when(publicationService.getActive()).thenReturn(List.of());

        mockMvc.perform(get("/publications/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    // --- GET /publications/me ---

    @Test
    @WithMockUser(username = OWNER_ID)
    void getMine_authenticated_returnsList() throws Exception {
        when(publicationService.getByOwner(OWNER_UUID)).thenReturn(List.of(buildResponse()));

        mockMvc.perform(get("/publications/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ownerId").value(OWNER_ID));
    }

    @Test
    void getMine_unauthenticated_returnsForbidden() throws Exception {
        mockMvc.perform(get("/publications/me"))
                .andExpect(status().isForbidden());
    }

    // --- GET /publications/{id} ---

    @Test
    void getById_publicEndpoint_returnsPublication() throws Exception {
        when(publicationService.getById(PUB_ID)).thenReturn(buildResponse());

        mockMvc.perform(get("/publications/" + PUB_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(PUB_ID.toString()))
                .andExpect(jsonPath("$.breed").value("Golden Retriever"));
    }

    // --- DELETE /publications/{id} ---

    @Test
    @WithMockUser(username = OWNER_ID)
    void delete_authenticated_returnsNoContent() throws Exception {
        doNothing().when(publicationService).delete(PUB_ID, OWNER_UUID);

        mockMvc.perform(delete("/publications/" + PUB_ID))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_unauthenticated_returnsForbidden() throws Exception {
        mockMvc.perform(delete("/publications/" + PUB_ID))
                .andExpect(status().isForbidden());
    }
}
