package com.training.on_class.infrastructure.persistenceadapter.adapters.external;

import com.training.on_class.domain.exceptions.BusinessException;
import com.training.on_class.infrastructure.adapters.external.adapter.CapacityExternalAdapter;
import com.training.on_class.infrastructure.adapters.external.dto.AdapterSuccessResponse;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings({"rawtypes", "unchecked"})
class CapacityExternalAdapterTest {

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;
    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;
    @Mock
    private WebClient.ResponseSpec responseSpec;

    private CapacityExternalAdapter adapter;

    @BeforeEach
    void setUp() {
        CircuitBreakerRegistry circuitBreakerRegistry = CircuitBreakerRegistry.ofDefaults();
        RetryRegistry retryRegistry = RetryRegistry.ofDefaults();

        adapter = new CapacityExternalAdapter(webClient, retryRegistry, circuitBreakerRegistry);
    }

    @Test
    void shouldReturnFalseWhenCapacityIdsListIsEmpty() {
        // Act
        Mono<Boolean> result = adapter.allCapacitiesExist(Collections.emptyList());

        // Assert
        StepVerifier.create(result)
          .expectNext(false)
          .verifyComplete();

        verify(webClient, never()).get();
    }

    @Test
    void shouldReturnFalseWhenCapacityIdsListIsNull() {
        // Act
        Mono<Boolean> result = adapter.allCapacitiesExist(null);

        // Assert
        StepVerifier.create(result)
          .expectNext(false)
          .verifyComplete();

        verify(webClient, never()).get();
    }

    @Test
    void shouldReturnTrueWhenExternalServiceValidatesCapacitiesSuccessfully() {
        // Arrange
        List<Long> capacityIds = List.of(1L, 2L, 3L);
        AdapterSuccessResponse<Boolean> successResponse = new AdapterSuccessResponse<>("Success", true);

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(Function.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class)))
          .thenReturn(Mono.just(successResponse));

        // Act
        Mono<Boolean> result = adapter.allCapacitiesExist(capacityIds);

        // Assert
        StepVerifier.create(result)
          .expectNext(true)
          .verifyComplete();

        verify(webClient, times(1)).get();
    }

    @Test
    void shouldThrowBusinessExceptionWhenExternalServiceReturnsHttpError() {
        // Arrange
        List<Long> capacityIds = List.of(1L, 99L);

        WebClientResponseException webClientError = WebClientResponseException.create(
          500, "Internal Server Error", null, null, null);

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(Function.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);

        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class)))
          .thenReturn(Mono.error(webClientError));

        // Act
        Mono<Boolean> result = adapter.allCapacitiesExist(capacityIds);

        // Assert
        StepVerifier.create(result)
          .expectErrorMatches(throwable ->
            throwable instanceof BusinessException &&
              throwable.getMessage().equals("El servicio de validación de capacidades no está disponible en este momento. Intente más tarde."))
          .verify();
    }

    @Test
    void shouldThrowBusinessExceptionWhenConnectionFails() {
        // Arrange
        List<Long> capacityIds = List.of(1L, 2L);

        RuntimeException connectionError = new RuntimeException("Connection refused");

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(Function.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class)))
          .thenReturn(Mono.error(connectionError));

        // Act
        Mono<Boolean> result = adapter.allCapacitiesExist(capacityIds);

        // Assert
        StepVerifier.create(result)
          .expectErrorMatches(throwable ->
            throwable instanceof BusinessException &&
              throwable.getMessage().equals("El servicio de validación de capacidades no está disponible en este momento. Intente más tarde."))
          .verify();
    }
}
