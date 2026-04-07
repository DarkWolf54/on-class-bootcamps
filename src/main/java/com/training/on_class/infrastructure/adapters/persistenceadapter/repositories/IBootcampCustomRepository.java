package com.training.on_class.infrastructure.adapters.persistenceadapter.repositories;

import com.training.on_class.infrastructure.adapters.persistenceadapter.entities.BootcampProjection;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IBootcampCustomRepository {
    Mono<List<BootcampProjection>> findBootcampsPaginatedCustom(
      int limit, int offset, String dbSortColumn, String dbSortDirection
    );

}
