package com.training.on_class.domain.ports.inbound;

import com.training.on_class.domain.model.Bootcamp;
import reactor.core.publisher.Mono;

public interface IBootcampServicePort {

    Mono<Bootcamp> saveBootcamp(Bootcamp bootcamp);

}
