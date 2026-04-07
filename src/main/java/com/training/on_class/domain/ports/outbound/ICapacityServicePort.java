package com.training.on_class.domain.ports.outbound;

import com.training.on_class.domain.model.Capacity;
import reactor.core.publisher.Mono;
import java.util.List;

public interface ICapacityServicePort {

    Mono<Boolean> allCapacitiesExist(List<Long> capacityIds);
    Mono<List<Capacity>> getCapacitiesByIds(List<Long> capacityIds);
}
