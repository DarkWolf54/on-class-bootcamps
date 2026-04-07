package com.training.on_class.infrastructure.entrypoints.rest.dto.response;

import java.util.List;

public record CapacityInfoResponse(Long id, String name, List<TechnologyInfoResponse> technologies) {}
