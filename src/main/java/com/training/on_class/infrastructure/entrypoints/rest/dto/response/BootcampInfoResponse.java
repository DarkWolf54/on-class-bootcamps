package com.training.on_class.infrastructure.entrypoints.rest.dto.response;

import java.time.LocalDate;
import java.util.List;

public record BootcampInfoResponse(
  Long id,
  String name,
  String description,
  LocalDate launchDate,
  Integer duration,
  List<CapacityInfoResponse> capacities
) {}
