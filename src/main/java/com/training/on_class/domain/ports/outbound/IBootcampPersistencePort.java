package com.training.on_class.domain.ports.outbound;

import com.training.on_class.domain.model.Bootcamp;
import reactor.core.publisher.Mono;

public interface IBootcampPersistencePort {

    Mono<Bootcamp> saveBootcamp(Bootcamp bootcamp);

}
