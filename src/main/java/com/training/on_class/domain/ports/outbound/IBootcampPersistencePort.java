package com.training.on_class.domain.ports.outbound;

import com.training.on_class.domain.model.Bootcamp;
import com.training.on_class.domain.model.BootcampReadModel;
import com.training.on_class.domain.model.PaginatedData;
import reactor.core.publisher.Mono;

public interface IBootcampPersistencePort {

    Mono<Bootcamp> saveBootcamp(Bootcamp bootcamp);
    Mono<PaginatedData<BootcampReadModel>> getAllBootcampsPaginated(int page, int size, String sortBy, String sortDirection);

}
