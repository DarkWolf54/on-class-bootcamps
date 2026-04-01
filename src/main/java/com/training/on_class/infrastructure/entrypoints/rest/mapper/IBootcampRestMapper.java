package com.training.on_class.infrastructure.entrypoints.rest.mapper;

import com.training.on_class.domain.model.Bootcamp;
import com.training.on_class.infrastructure.entrypoints.rest.dto.request.BootcampRequest;
import com.training.on_class.infrastructure.entrypoints.rest.dto.response.BootcampResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface IBootcampRestMapper {

    default Bootcamp toDomain(BootcampRequest request) {
        if (request == null) {
            return null;
        }
        return new Bootcamp(
          null,
          request.getName(),
          request.getDescription(),
          request.getLaunchDate(),
          request.getDuration(),
          request.getCapacityIds()
        );
    }

    BootcampResponse toResponse(Bootcamp bootcamp);
}
