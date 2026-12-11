package com.gon.store.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SaleItemRequestDTO(
    @NotNull Long videogameId,
    @Min(1) @Max(10) int quantity
) {}
