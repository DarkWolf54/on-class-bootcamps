package com.training.on_class.domain.ports.inbound;

import com.training.on_class.domain.model.Bootcamp;
import com.training.on_class.domain.model.BootcampInfo;
import com.training.on_class.domain.model.PaginatedData;
import reactor.core.publisher.Mono;

public interface IBootcampServicePort {

    Mono<Bootcamp> saveBootcamp(Bootcamp bootcamp);
    Mono<PaginatedData<BootcampInfo>> getAllBootcamps(int page, int size, String sortBy, String sortDirection);

}
