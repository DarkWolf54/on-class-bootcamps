package com.training.on_class.infrastructure.adapters.persistenceadapter.entities;

import java.time.LocalDate;
import java.util.List;

public record BootcampProjection(
  Long id,
  String name,
  String description,
  LocalDate launchDate,
  Integer duration,
  Integer capacityCount,
  List<Long> capacityIds
) {}
