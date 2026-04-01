package com.training.on_class.domain.usecase;

import com.training.on_class.domain.exceptions.BusinessException;
import com.training.on_class.domain.model.Bootcamp;
import com.training.on_class.domain.ports.inbound.IBootcampServicePort;
import com.training.on_class.domain.ports.outbound.IBootcampPersistencePort;
import com.training.on_class.domain.ports.outbound.ICapacityServicePort;
import reactor.core.publisher.Mono;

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
}
