package com.training.on_class.infrastructure.adapters.external.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AdapterSuccessResponse<T> {
    private String message;
    private T data;
}
