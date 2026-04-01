package com.training.on_class.infrastructure.adapters.persistenceadapter.adapter;

import com.training.on_class.domain.model.Bootcamp;
import com.training.on_class.domain.ports.outbound.IBootcampPersistencePort;
import com.training.on_class.infrastructure.adapters.persistenceadapter.entities.BootcampCapacityEntity;
import com.training.on_class.infrastructure.adapters.persistenceadapter.entities.BootcampEntity;
import com.training.on_class.infrastructure.adapters.persistenceadapter.mappers.IBootcampPersistenceMapper;
import com.training.on_class.infrastructure.adapters.persistenceadapter.repositories.IBootcampCapacityRepository;
import com.training.on_class.infrastructure.adapters.persistenceadapter.repositories.IBootcampRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
public class BootcampPersistenceAdapter implements IBootcampPersistencePort {

    private final IBootcampRepository bootcampRepository;
    private final IBootcampCapacityRepository bootcampCapacityRepository;
    private final IBootcampPersistenceMapper mapper;

    @Override
    public Mono<Bootcamp> saveBootcamp(Bootcamp bootcamp) {
        BootcampEntity bootcampEntity = mapper.toEntity(bootcamp);

        return bootcampRepository.save(bootcampEntity)
          .flatMap(savedBootcamp -> {
              List<BootcampCapacityEntity> relations = bootcamp.getCapacityIds().stream()
                .map(capacityId -> new BootcampCapacityEntity(null, savedBootcamp.getId(), capacityId))
                .toList();

              return bootcampCapacityRepository.saveAll(relations)
                .collectList()
                .map(ignored -> mapper.toDomain(savedBootcamp, bootcamp.getCapacityIds()));
          });
    }
}