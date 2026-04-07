package com.training.on_class.infrastructure.entrypoints.rest.mapper;

import com.training.on_class.domain.model.Bootcamp;
import com.training.on_class.domain.model.BootcampInfo;
import com.training.on_class.domain.model.PaginatedData;
import com.training.on_class.infrastructure.entrypoints.rest.dto.request.BootcampRequest;
import com.training.on_class.infrastructure.entrypoints.rest.dto.response.BootcampInfoResponse;
import com.training.on_class.infrastructure.entrypoints.rest.dto.response.BootcampResponse;
import com.training.on_class.infrastructure.entrypoints.rest.dto.response.PaginationResponse;
import org.mapstruct.Mapper;

import java.util.List;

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

    BootcampInfoResponse toInfoResponse(BootcampInfo bootcampInfo);

    default PaginationResponse<BootcampInfoResponse> toPaginatedResponse(PaginatedData<BootcampInfo> paginatedData) {
        if (paginatedData == null) {
            return null;
        }

        List<BootcampInfoResponse> content = paginatedData.content().stream()
          .map(this::toInfoResponse)
          .toList();

        return new PaginationResponse<>(
          content,
          paginatedData.page(),
          paginatedData.size(),
          paginatedData.totalElements(),
          paginatedData.totalPages()
        );
    }
}
