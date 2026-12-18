package com.gon.store.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SaleRequestDTO(
    
    @NotNull(message = "IdCustomer is required")
    Long idCustomer,

    @NotEmpty(message = "The list of items cannot be empty")
    @Size(max = 25, message = "Maximum 25 distinct items per order")
    List<@NotNull @Valid SaleItemRequestDTO> items
) {}
