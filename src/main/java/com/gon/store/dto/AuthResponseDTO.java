package com.gon.store.dto;

public record AuthResponseDTO(
    String token,
    String username,
    String role
) {}
