package com.training.on_class.domain.usecase;

import com.training.on_class.domain.exceptions.BusinessException;
import com.training.on_class.domain.model.Bootcamp;
import com.training.on_class.domain.ports.outbound.IBootcampPersistencePort;
import com.training.on_class.domain.ports.outbound.ICapacityServicePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BootcampUseCaseTest {

    @Mock
    private IBootcampPersistencePort bootcampPersistencePort;

    @Mock
    private ICapacityServicePort capacityServicePort;

    @InjectMocks
    private BootcampUseCase bootcampUseCase;

    @Test
    void shouldSaveBootcampWhenAllCapacitiesExist() {
        // Arrange
        List<Long> capacityIds = Arrays.asList(1L, 2L, 3L);
        Bootcamp validBootcamp = new Bootcamp(null, "Bootcamp Java", "Descripción", LocalDate.now(), 12, capacityIds);
        Bootcamp savedBootcamp = new Bootcamp(1L, "Bootcamp Java", "Descripción", LocalDate.now(), 12, capacityIds);

        when(capacityServicePort.allCapacitiesExist(validBootcamp.getCapacityIds()))
          .thenReturn(Mono.just(true));

        when(bootcampPersistencePort.saveBootcamp(any(Bootcamp.class)))
          .thenReturn(Mono.just(savedBootcamp));

        // Act
        Mono<Bootcamp> result = bootcampUseCase.saveBootcamp(validBootcamp);

        // Assert
        StepVerifier.create(result)
          .expectNext(savedBootcamp)
          .verifyComplete();

        verify(capacityServicePort, times(1)).allCapacitiesExist(anyList());
        verify(bootcampPersistencePort, times(1)).saveBootcamp(any(Bootcamp.class));
    }

    @Test
    void shouldThrowExceptionWhenCapacitiesDoNotExist() {
        // Arrange
        List<Long> capacityIds = Arrays.asList(1L, 99L);
        Bootcamp validBootcamp = new Bootcamp(null, "Bootcamp Node", "Descripción", LocalDate.now(), 10, capacityIds);

        when(capacityServicePort.allCapacitiesExist(validBootcamp.getCapacityIds()))
          .thenReturn(Mono.just(false));

        // Act
        Mono<Bootcamp> result = bootcampUseCase.saveBootcamp(validBootcamp);

        // Assert
        StepVerifier.create(result)
          .expectErrorMatches(throwable ->
            throwable instanceof BusinessException &&
              throwable.getMessage().equals("Una o más capacidades proporcionadas no existen en el sistema."))
          .verify();

        verify(capacityServicePort, times(1)).allCapacitiesExist(anyList());
        verify(bootcampPersistencePort, never()).saveBootcamp(any(Bootcamp.class));
    }


    @Test
    void shouldFailToCreateBootcampWhenCapacitiesAreMoreThanFour() {
        // Arrange
        List<Long> tooManyCapacities = Arrays.asList(1L, 2L, 3L, 4L, 5L);

        // Act & Assert
        assertThatThrownBy(() -> new Bootcamp(null, "Bootcamp", "Desc", LocalDate.now(), 10, tooManyCapacities))
          .isInstanceOf(BusinessException.class)
          .hasMessage("Un bootcamp no puede tener más de 4 capacidades.");
    }

    @Test
    void shouldFailToCreateBootcampWhenCapacitiesAreDuplicated() {
        // Arrange
        List<Long> duplicatedCapacities = Arrays.asList(1L, 1L, 2L);

        // Act & Assert
        assertThatThrownBy(() -> new Bootcamp(null, "Bootcamp", "Desc", LocalDate.now(), 10, duplicatedCapacities))
          .isInstanceOf(BusinessException.class)
          .hasMessage("El bootcamp no puede tener capacidades duplicadas.");
    }
}
