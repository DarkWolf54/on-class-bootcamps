package com.training.on_class.infrastructure.entrypoints.rest.controller;


import com.training.on_class.domain.ports.inbound.IBootcampServicePort;
import com.training.on_class.infrastructure.entrypoints.rest.dto.request.BootcampRequest;
import com.training.on_class.infrastructure.entrypoints.rest.dto.response.BootcampInfoResponse;
import com.training.on_class.infrastructure.entrypoints.rest.dto.response.BootcampResponse;
import com.training.on_class.infrastructure.entrypoints.rest.dto.response.PaginationResponse;
import com.training.on_class.infrastructure.entrypoints.rest.dto.response.SuccessResponse;
import com.training.on_class.infrastructure.entrypoints.rest.mapper.IBootcampRestMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/bootcamps")
@RequiredArgsConstructor
@Tag(name = "Bootcamp", description = "Endpoints para la gestión de bootcamps")
public class BootcampController {

    private final IBootcampServicePort bootcampServicePort;
    private final IBootcampRestMapper mapper;

    @Operation(summary = "Crear un nuevo bootcamp",
      description = "Registra un bootcamp validando que tenga entre 1 y 4 capacidades y que estas existan en el sistema.")
    @ApiResponses(value = {
      @ApiResponse(responseCode = "201", description = "Bootcamp creado exitosamente",
        content = @Content(mediaType = "application/json", schema = @Schema(implementation = SuccessResponse.class))),
      @ApiResponse(responseCode = "400", description = "Error de validación o capacidades inexistentes/duplicadas"),
      @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
      @ApiResponse(responseCode = "403", description = "El usuario no tiene el rol necesario (ADMIN)")
    })

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<SuccessResponse<BootcampResponse>> createBootcamp(
      @Valid @RequestBody Mono<BootcampRequest> requestMono) {

        return requestMono
          .map(mapper::toDomain)
          .flatMap(bootcampServicePort::saveBootcamp)
          .map(mapper::toResponse)
          .map(dto -> new SuccessResponse<>("Bootcamp creado exitosamente", dto));
    }

    @Operation(summary = "Listar bootcamps paginados",
      description = "Devuelve un listado paginado de bootcamps enriquecidos con sus capacidades y tecnologías. Permite ordenar por 'name' o 'capacityCount' de forma 'asc' o 'desc'.")
    @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Bootcamps obtenidos exitosamente"),
      @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
      @ApiResponse(responseCode = "403", description = "El usuario no tiene el rol necesario (ADMIN)")
    })
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<SuccessResponse<PaginationResponse<BootcampInfoResponse>>> getAllBootcamps(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(defaultValue = "name") String sortBy,
      @RequestParam(defaultValue = "asc") String sortDirection) {

        return bootcampServicePort.getAllBootcamps(page, size, sortBy, sortDirection)
          .map(mapper::toPaginatedResponse)
          .map(paginatedDto -> new SuccessResponse<>("Bootcamps obtenidos exitosamente", paginatedDto));
    }
}
