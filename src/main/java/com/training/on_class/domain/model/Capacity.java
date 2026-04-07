package com.training.on_class.domain.model;

import java.util.List;

public record Capacity(Long id, String name, List<Technology> technologies) {
}
