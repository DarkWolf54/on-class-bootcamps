package com.training.on_class.infrastructure.entrypoints.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Objeto de petición para crear un Bootcamp")
public class BootcampRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Schema(description = "Nombre del bootcamp", example = "Bootcamp Java Angular")
    private String name;

    @NotBlank(message = "La descripción es obligatoria")
    @Schema(description = "Descripción del bootcamp", example = "Formación fullstack intensiva")
    private String description;

    @NotNull(message = "La fecha de lanzamiento es obligatoria")
    @FutureOrPresent(message = "La fecha de lanzamiento debe ser hoy o en el futuro")
    @Schema(description = "Fecha de inicio del bootcamp", example = "2026-05-01")
    private LocalDate launchDate;

    @NotNull(message = "La duración es obligatoria")
    @Min(value = 1, message = "La duración mínima es 1")
    @Schema(description = "Duración del bootcamp (ej. en semanas)", example = "12")
    private Integer duration;

    @NotEmpty(message = "Debe proporcionar al menos un ID de capacidad")
    @Size(min = 1, max = 4, message = "Un bootcamp debe tener entre 1 y 4 capacidades")
    @Schema(description = "Lista de IDs de las capacidades asociadas", example = "[1, 2, 3]")
    private List<Long> capacityIds;
}
