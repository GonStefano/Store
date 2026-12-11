package com.gon.store.dto;

import java.math.BigDecimal;

public record SaleItemResponseDTO(
    Long videogameId,
    String videogameTitle,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal subtotal
) {}
