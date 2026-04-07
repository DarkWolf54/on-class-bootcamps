package com.training.on_class.infrastructure.adapters.external.dto;

import java.util.List;

public record CapacityAdapterDto(Long id, String name, List<TechnologyAdapterDto> technologies) {}
