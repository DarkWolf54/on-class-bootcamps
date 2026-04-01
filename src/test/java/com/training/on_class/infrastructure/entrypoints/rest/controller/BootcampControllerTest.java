package com.training.on_class.infrastructure.entrypoints.rest.controller;


import com.training.on_class.domain.exceptions.BusinessException;
import com.training.on_class.domain.model.Bootcamp;
import com.training.on_class.domain.ports.inbound.IBootcampServicePort;
import com.training.on_class.infrastructure.entrypoints.rest.dto.request.BootcampRequest;
import com.training.on_class.infrastructure.entrypoints.rest.dto.response.BootcampResponse;
import com.training.on_class.infrastructure.entrypoints.rest.exception.GlobalExceptionHandler;
import com.training.on_class.infrastructure.entrypoints.rest.mapper.IBootcampRestMapper;
import com.training.on_class.infrastructure.entrypoints.rest.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@WebFluxTest(controllers = BootcampController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class BootcampControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private IBootcampServicePort bootcampServicePort;

    @MockitoBean
    private IBootcampRestMapper mapper;

    @Test
    @WithMockUser(roles = "ADMIN")
    void createBootcamp_Success() {
        // Arrange
        List<Long> capacityIds = Arrays.asList(1L, 2L, 3L);
        LocalDate futureDate = LocalDate.now().plusDays(10);

        BootcampRequest request = new BootcampRequest(
          "Bootcamp Java", "Aprende Java reactivo", futureDate, 12, capacityIds);

        Bootcamp mappedBootcamp = new Bootcamp(
          null, "Bootcamp Java", "Aprende Java reactivo", futureDate, 12, capacityIds);

        Bootcamp savedBootcamp = new Bootcamp(
          1L, "Bootcamp Java", "Aprende Java reactivo", futureDate, 12, capacityIds);

        BootcampResponse responseDto = new BootcampResponse(
          1L, "Bootcamp Java", "Aprende Java reactivo", futureDate, 12, capacityIds);

        when(mapper.toDomain(any(BootcampRequest.class))).thenReturn(mappedBootcamp);
        when(bootcampServicePort.saveBootcamp(any(Bootcamp.class))).thenReturn(Mono.just(savedBootcamp));
        when(mapper.toResponse(any(Bootcamp.class))).thenReturn(responseDto);

        // Act & Assert
        webTestClient.post()
          .uri("/api/v1/bootcamps")
          .contentType(MediaType.APPLICATION_JSON)
          .bodyValue(request)
          .exchange()
          .expectStatus().isCreated()
          .expectBody()
          .jsonPath("$.message").isEqualTo("Bootcamp creado exitosamente")
          .jsonPath("$.data.id").isEqualTo(1)
          .jsonPath("$.data.name").isEqualTo("Bootcamp Java");

        verify(mapper, times(1)).toDomain(any(BootcampRequest.class));
        verify(bootcampServicePort, times(1)).saveBootcamp(any(Bootcamp.class));
        verify(mapper, times(1)).toResponse(any(Bootcamp.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createBootcamp_Returns400_WhenLaunchDateIsInPast() {
        // Arrange
        LocalDate pastDate = LocalDate.now().minusDays(1);
        BootcampRequest request = new BootcampRequest(
          "Bootcamp", "Desc", pastDate, 10, Arrays.asList(1L, 2L));

        // Act & Assert
        webTestClient.post()
          .uri("/api/v1/bootcamps")
          .contentType(MediaType.APPLICATION_JSON)
          .bodyValue(request)
          .exchange()
          .expectStatus().isBadRequest()
          .expectBody()
          .jsonPath("$.message").value(msg -> assertThat((String)msg).contains("La fecha de lanzamiento debe ser hoy o en el futuro"));

        verify(bootcampServicePort, never()).saveBootcamp(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createBootcamp_Returns400_WhenCapacitiesExceedLimit() {
        // Arrange
        List<Long> tooManyCapacities = Arrays.asList(1L, 2L, 3L, 4L, 5L);
        BootcampRequest request = new BootcampRequest(
          "Bootcamp", "Desc", LocalDate.now().plusDays(1), 10, tooManyCapacities);

        // Act & Assert
        webTestClient.post()
          .uri("/api/v1/bootcamps")
          .contentType(MediaType.APPLICATION_JSON)
          .bodyValue(request)
          .exchange()
          .expectStatus().isBadRequest()
          .expectBody()
          .jsonPath("$.message").value(msg -> assertThat((String)msg).contains("Un bootcamp debe tener entre 1 y 4 capacidades"));

        verify(bootcampServicePort, never()).saveBootcamp(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createBootcamp_Returns400_WhenCapacitiesDoNotExist() {
        // Arrange
        BootcampRequest request = new BootcampRequest(
          "Bootcamp", "Desc", LocalDate.now().plusDays(1), 10, Arrays.asList(1L, 99L));

        Bootcamp mappedBootcamp = new Bootcamp(
          null, "Bootcamp", "Desc", LocalDate.now().plusDays(1), 10, Arrays.asList(1L, 99L));

        when(mapper.toDomain(any(BootcampRequest.class))).thenReturn(mappedBootcamp);

        when(bootcampServicePort.saveBootcamp(any(Bootcamp.class)))
          .thenReturn(Mono.error(new BusinessException("Una o más capacidades proporcionadas no existen en el sistema.")));

        // Act & Assert
        webTestClient.post()
          .uri("/api/v1/bootcamps")
          .contentType(MediaType.APPLICATION_JSON)
          .bodyValue(request)
          .exchange()
          .expectStatus().isBadRequest()
          .expectBody()
          .jsonPath("$.message").isEqualTo("Una o más capacidades proporcionadas no existen en el sistema.");
    }

    @Test
    @WithMockUser(roles = "TUTOR")
    void createBootcamp_Returns403_WhenUserIsNotAdmin() {
        // Arrange
        BootcampRequest request = new BootcampRequest(
          "Bootcamp", "Desc", LocalDate.now().plusDays(1), 10, Arrays.asList(1L, 2L));

        // Act & Assert
        webTestClient.post()
          .uri("/api/v1/bootcamps")
          .contentType(MediaType.APPLICATION_JSON)
          .bodyValue(request)
          .exchange()
          .expectStatus().isForbidden();

        verify(bootcampServicePort, never()).saveBootcamp(any());
    }
}
