package com.training.on_class.domain.usecase;

import com.training.on_class.domain.exceptions.BusinessException;
import com.training.on_class.domain.model.*;
import com.training.on_class.domain.ports.inbound.IBootcampServicePort;
import com.training.on_class.domain.ports.outbound.IBootcampPersistencePort;
import com.training.on_class.domain.ports.outbound.ICapacityServicePort;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BootcampUseCase implements IBootcampServicePort {

    private final IBootcampPersistencePort bootcampPersistencePort;
    private final ICapacityServicePort capacityServicePort;

    public BootcampUseCase(IBootcampPersistencePort bootcampPersistencePort, ICapacityServicePort capacityServicePort) {
        this.bootcampPersistencePort = bootcampPersistencePort;
        this.capacityServicePort = capacityServicePort;
    }

    @Override
    public Mono<Bootcamp> saveBootcamp(Bootcamp bootcamp) {
        return capacityServicePort.allCapacitiesExist(bootcamp.getCapacityIds())
          .flatMap(allExist -> {
              if (Boolean.FALSE.equals(allExist)) {
                  return Mono.error(new BusinessException("Una o más capacidades proporcionadas no existen en el sistema."));
              }
              return bootcampPersistencePort.saveBootcamp(bootcamp);
          });
    }

    @Override
    public Mono<PaginatedData<BootcampInfo>> getAllBootcamps(int page, int size, String sortBy, String sortDirection) {

        return bootcampPersistencePort.getAllBootcampsPaginated(page, size, sortBy, sortDirection)
          .flatMap(paginatedReadModels -> {
              List<BootcampReadModel> readModels = paginatedReadModels.content();

              if (readModels.isEmpty()) {
                  return Mono.just(new PaginatedData<>(
                    List.of(),
                    paginatedReadModels.page(),
                    paginatedReadModels.size(),
                    paginatedReadModels.totalElements(),
                    paginatedReadModels.totalPages()
                  ));
              }

              List<Long> uniqueCapacityIds = readModels.stream()
                .flatMap(bootcamp -> bootcamp.capacityIds().stream())
                .distinct()
                .toList();

              return capacityServicePort.getCapacitiesByIds(uniqueCapacityIds)
                .map(capacities -> {

                    Map<Long, Capacity> capacityMap = capacities.stream()
                      .collect(Collectors.toMap(Capacity::id, capacity -> capacity));

                    List<BootcampInfo> bootcampInfos = readModels.stream()
                      .map(readModel -> {
                          List<Capacity> bootcampCapacities = readModel.capacityIds().stream()
                            .map(capacityMap::get)
                            .toList();

                          return new BootcampInfo(
                            readModel.id(),
                            readModel.name(),
                            readModel.description(),
                            readModel.launchDate(),
                            readModel.duration(),
                            bootcampCapacities
                          );
                      })
                      .toList();

                    return new PaginatedData<>(
                      bootcampInfos,
                      paginatedReadModels.page(),
                      paginatedReadModels.size(),
                      paginatedReadModels.totalElements(),
                      paginatedReadModels.totalPages()
                    );
                });
          });
    }
}
