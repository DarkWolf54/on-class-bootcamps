package com.training.on_class.infrastructure.persistenceadapter.adapters.persistenceadapter.adapter;

import com.training.on_class.domain.model.Bootcamp;
import com.training.on_class.infrastructure.adapters.persistenceadapter.adapter.BootcampPersistenceAdapter;
import com.training.on_class.infrastructure.adapters.persistenceadapter.entities.BootcampCapacityEntity;
import com.training.on_class.infrastructure.adapters.persistenceadapter.entities.BootcampEntity;
import com.training.on_class.infrastructure.adapters.persistenceadapter.mappers.IBootcampPersistenceMapper;
import com.training.on_class.infrastructure.adapters.persistenceadapter.repositories.IBootcampCapacityRepository;
import com.training.on_class.infrastructure.adapters.persistenceadapter.repositories.IBootcampRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BootcampPersistenceAdapterTest {

    @Mock
    private IBootcampRepository bootcampRepository;

    @Mock
    private IBootcampCapacityRepository bootcampCapacityRepository;

    @Mock
    private IBootcampPersistenceMapper mapper;

    @InjectMocks
    private BootcampPersistenceAdapter adapter;

    @Test
    void shouldSaveBootcampAndRelationsSuccessfully() {
        // Arrange
        List<Long> capacityIds = Arrays.asList(1L, 2L);
        LocalDate launchDate = LocalDate.now().plusDays(5);

        Bootcamp domainBootcamp = new Bootcamp(null, "Java Reactive", "Desc", launchDate, 12, capacityIds);
        BootcampEntity unsavedEntity = new BootcampEntity(null, "Java Reactive", "Desc", launchDate, 12);
        BootcampEntity savedEntity = new BootcampEntity(10L, "Java Reactive", "Desc", launchDate, 12);

        BootcampCapacityEntity rel1 = new BootcampCapacityEntity(100L, 10L, 1L);
        BootcampCapacityEntity rel2 = new BootcampCapacityEntity(101L, 10L, 2L);

        Bootcamp expectedFinalBootcamp = new Bootcamp(10L, "Java Reactive", "Desc", launchDate, 12, capacityIds);

        when(mapper.toEntity(domainBootcamp)).thenReturn(unsavedEntity);
        when(bootcampRepository.save(unsavedEntity)).thenReturn(Mono.just(savedEntity));
        when(bootcampCapacityRepository.saveAll(anyIterable())).thenReturn(Flux.just(rel1, rel2));
        when(mapper.toDomain(savedEntity, capacityIds)).thenReturn(expectedFinalBootcamp);

        // Act
        Mono<Bootcamp> result = adapter.saveBootcamp(domainBootcamp);

        // Assert
        StepVerifier.create(result)
          .expectNext(expectedFinalBootcamp)
          .verifyComplete();

        verify(mapper, times(1)).toEntity(domainBootcamp);
        verify(bootcampRepository, times(1)).save(unsavedEntity);
        verify(bootcampCapacityRepository, times(1)).saveAll(anyIterable());
        verify(mapper, times(1)).toDomain(savedEntity, capacityIds);
    }

    @Test
    void shouldPropagateErrorWhenBootcampRepositoryFails() {
        // Arrange
        List<Long> capacityIds = Arrays.asList(1L, 2L);
        Bootcamp domainBootcamp = new Bootcamp(null, "Java Reactive", "Desc", LocalDate.now(), 12, capacityIds);
        BootcampEntity unsavedEntity = new BootcampEntity(null, "Java Reactive", "Desc", LocalDate.now(), 12);

        when(mapper.toEntity(domainBootcamp)).thenReturn(unsavedEntity);
        when(bootcampRepository.save(unsavedEntity)).thenReturn(Mono.error(new RuntimeException("Error en la tabla bootcamp")));

        // Act
        Mono<Bootcamp> result = adapter.saveBootcamp(domainBootcamp);

        // Assert
        StepVerifier.create(result)
          .expectErrorMessage("Error en la tabla bootcamp")
          .verify();

        verify(bootcampRepository, times(1)).save(unsavedEntity);
        verify(bootcampCapacityRepository, never()).saveAll(anyIterable());
        verify(mapper, never()).toDomain(any(), any());
    }

    @Test
    void shouldPropagateErrorWhenCapacityRepositoryFails() {
        // Arrange
        List<Long> capacityIds = Arrays.asList(1L, 2L);
        Bootcamp domainBootcamp = new Bootcamp(null, "Java Reactive", "Desc", LocalDate.now(), 12, capacityIds);
        BootcampEntity unsavedEntity = new BootcampEntity(null, "Java Reactive", "Desc", LocalDate.now(), 12);
        BootcampEntity savedEntity = new BootcampEntity(10L, "Java Reactive", "Desc", LocalDate.now(), 12);

        when(mapper.toEntity(domainBootcamp)).thenReturn(unsavedEntity);
        when(bootcampRepository.save(unsavedEntity)).thenReturn(Mono.just(savedEntity));

        when(bootcampCapacityRepository.saveAll(anyIterable())).thenReturn(Flux.error(new RuntimeException("Error en la tabla intermedia")));

        // Act
        Mono<Bootcamp> result = adapter.saveBootcamp(domainBootcamp);

        // Assert
        StepVerifier.create(result)
          .expectErrorMessage("Error en la tabla intermedia")
          .verify();

        verify(bootcampRepository, times(1)).save(unsavedEntity);
        verify(bootcampCapacityRepository, times(1)).saveAll(anyIterable());
        verify(mapper, never()).toDomain(any(), any());
    }
}
