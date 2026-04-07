package com.training.on_class.infrastructure.adapters.persistenceadapter.adapter;

import com.training.on_class.domain.model.Bootcamp;
import com.training.on_class.domain.model.BootcampReadModel;
import com.training.on_class.domain.model.PaginatedData;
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

    @Override
    public Mono<PaginatedData<BootcampReadModel>> getAllBootcampsPaginated(int page, int size, String sortBy, String sortDirection) {

        String dbSortColumn = "capacityCount".equalsIgnoreCase(sortBy) ? "capacity_count" : "b.name";
        String dbSortDirection = "desc".equalsIgnoreCase(sortDirection) ? "DESC" : "ASC";
        int offset = page * size;

        Mono<Long> totalElementsMono = bootcampRepository.countAllBootcamps().defaultIfEmpty(0L);

        Mono<List<BootcampReadModel>> dataMono = bootcampRepository
          .findBootcampsPaginatedCustom(size, offset, dbSortColumn, dbSortDirection)
          .map(projections -> projections.stream()
            .map(p -> new BootcampReadModel(
              p.id(), p.name(), p.description(), p.launchDate(), p.duration(),
              p.capacityCount(), p.capacityIds()
            ))
            .toList()
          );

        return Mono.zip(dataMono, totalElementsMono)
          .map(tuple -> {
              List<BootcampReadModel> bootcamps = tuple.getT1();
              Long totalElements = tuple.getT2();
              int totalPages = (int) Math.ceil((double) totalElements / size);
              return new PaginatedData<>(bootcamps, page, size, totalElements, totalPages);
          });
    }
}