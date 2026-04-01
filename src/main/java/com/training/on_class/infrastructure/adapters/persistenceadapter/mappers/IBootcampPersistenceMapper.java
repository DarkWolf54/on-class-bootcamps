package com.training.on_class.infrastructure.adapters.persistenceadapter.mappers;

import com.training.on_class.domain.model.Bootcamp;
import com.training.on_class.infrastructure.adapters.persistenceadapter.entities.BootcampEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IBootcampPersistenceMapper {

    BootcampEntity toEntity(Bootcamp bootcamp);

    default Bootcamp toDomain(BootcampEntity entity, List<Long> capacityIds) {
        if (entity == null) {
            return null;
        }
        return new Bootcamp(
          entity.getId(),
          entity.getName(),
          entity.getDescription(),
          entity.getLaunchDate(),
          entity.getDuration(),
          capacityIds
        );
    }
}
