package com.training.on_class.domain.model;

import java.time.LocalDate;
import java.util.List;

public record BootcampReadModel(
  Long id,
  String name,
  String description,
  LocalDate launchDate,
  Integer duration,
  Integer capacityCount,
  List<Long> capacityIds
) {}
