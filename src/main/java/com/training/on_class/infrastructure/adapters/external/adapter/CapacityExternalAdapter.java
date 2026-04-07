package com.training.on_class.infrastructure.adapters.external.adapter;

import com.training.on_class.domain.exceptions.BusinessException;
import com.training.on_class.domain.model.Capacity;
import com.training.on_class.domain.model.Technology;
import com.training.on_class.domain.ports.outbound.ICapacityServicePort;
import com.training.on_class.infrastructure.adapters.external.dto.AdapterSuccessResponse;
import com.training.on_class.infrastructure.adapters.external.dto.CapacityAdapterDto;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.github.resilience4j.reactor.retry.RetryOperator;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
public class CapacityExternalAdapter implements ICapacityServicePort {

    private final WebClient capacityWebClient;
    private final Retry retry;
    private final CircuitBreaker circuitBreaker;

    public CapacityExternalAdapter(WebClient capacityWebClient,
                                   RetryRegistry retryRegistry,
                                   CircuitBreakerRegistry circuitBreakerRegistry) {
        this.capacityWebClient = capacityWebClient;
        this.retry = retryRegistry.retry("capacityService");
        this.circuitBreaker = circuitBreakerRegistry.circuitBreaker("capacityService");
    }

    @Override
    public Mono<Boolean> allCapacitiesExist(List<Long> capacityIds) {
        if (capacityIds == null || capacityIds.isEmpty()) {
            return Mono.just(false);
        }

        String idsParam = capacityIds.stream()
          .map(String::valueOf)
          .collect(Collectors.joining(","));

        log.info("Llamando al MS de Capacidades para validar IDs: {}", idsParam);

        return capacityWebClient.get()
          .uri(uriBuilder -> uriBuilder
            .path("/api/v1/capacities/validate")
            .queryParam("ids", idsParam)
            .build())
          .retrieve()
          .bodyToMono(new ParameterizedTypeReference<AdapterSuccessResponse<Boolean>>() {})
          .map(AdapterSuccessResponse::getData)
          .transformDeferred(RetryOperator.of(retry))
          .transformDeferred(CircuitBreakerOperator.of(circuitBreaker))
          .onErrorResume(ex -> handleValidationFailed(idsParam, ex));
    }

    private Mono<Boolean> handleValidationFailed(String idsParam, Throwable ex) {
        if (ex instanceof WebClientResponseException webEx) {
            log.error("Error HTTP {} del MS de Capacidades al validar IDs {}. Respuesta: {}",
              webEx.getStatusCode(), idsParam, webEx.getResponseBodyAsString(), ex);
        } else {
            log.error("Fallo de conexión o timeout con MS de Capacidades al validar IDs {}. Causa: {}",
              idsParam, ex.getMessage(), ex);
        }

        return Mono.error(new BusinessException("El servicio de validación de capacidades no está disponible en este momento. Intente más tarde."));
    }

    @Override
    public Mono<List<Capacity>> getCapacitiesByIds(List<Long> capacityIds) {
        if (capacityIds == null || capacityIds.isEmpty()) {
            return Mono.just(List.of());
        }

        String idsParam = capacityIds.stream()
          .map(String::valueOf)
          .collect(Collectors.joining(","));

        log.info("Llamando al MS de Capacidades para obtener datos completos de los IDs: {}", idsParam);

        return capacityWebClient.get()
          .uri(uriBuilder -> uriBuilder
            .path("/api/v1/capacities/search") // ⚠️ Asegúrate de crear este endpoint en el otro MS
            .queryParam("ids", idsParam)
            .build())
          .retrieve()
          .bodyToMono(new ParameterizedTypeReference<AdapterSuccessResponse<List<CapacityAdapterDto>>>() {})
          .map(AdapterSuccessResponse::getData)
          // Transformamos los DTOs recibidos a nuestros Modelos de Dominio
          .map(dtos -> dtos.stream()
            .map(dto -> {
                List<Technology> domainTechnologies = dto.technologies().stream()
                  .map(techDto -> new Technology(techDto.id(), techDto.name()))
                  .toList();
                return new Capacity(dto.id(), dto.name(), domainTechnologies);
            })
            .toList())
          .transformDeferred(RetryOperator.of(retry))
          .transformDeferred(CircuitBreakerOperator.of(circuitBreaker))
          .onErrorResume(ex -> handleFetchFailed(idsParam, ex));
    }

    private Mono<List<Capacity>> handleFetchFailed(String idsParam, Throwable ex) {
        if (ex instanceof WebClientResponseException webEx) {
            log.error("Error HTTP {} del MS de Capacidades al obtener información de IDs {}. Respuesta: {}",
              webEx.getStatusCode(), idsParam, webEx.getResponseBodyAsString(), ex);
        } else {
            log.error("Fallo de conexión o timeout con MS de Capacidades al obtener información de IDs {}. Causa: {}",
              idsParam, ex.getMessage(), ex);
        }

        return Mono.error(new BusinessException("Error al obtener la información de las capacidades asociadas."));
    }
}