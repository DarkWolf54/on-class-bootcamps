package com.training.on_class.domain.model;

import java.util.List;

public record PaginatedData<T>(
  List<T> content,
  int page,
  int size,
  long totalElements,
  int totalPages
) {
}
