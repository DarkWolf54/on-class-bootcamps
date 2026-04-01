package com.training.on_class.infrastructure.adapters.persistenceadapter.repositories;

import com.training.on_class.infrastructure.adapters.persistenceadapter.entities.BootcampCapacityEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface IBootcampCapacityRepository extends ReactiveCrudRepository<BootcampCapacityEntity, Long> {
}
