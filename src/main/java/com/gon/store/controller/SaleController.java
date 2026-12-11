package com.gon.store.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.gon.store.dto.SaleRequestDTO;
import com.gon.store.dto.SaleResponseDTO;
import com.gon.store.entity.User;
import com.gon.store.service.SaleService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

import java.net.URI;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/sale")
public class SaleController {
    private final SaleService saleService;

    public SaleController(SaleService saleService){
        this.saleService = saleService;
    }

    @Operation(summary = "Register a new sale.", description = "Processes and records a new video game sale for a customer.")
    @PostMapping
    public ResponseEntity<Void> createSale(@Valid @RequestBody SaleRequestDTO saleRequestDTO, UriComponentsBuilder uri, @AuthenticationPrincipal User user) {
        SaleResponseDTO sale = saleService.createSale(saleRequestDTO, user);
        URI locationOfNewSale = uri
            .path("/api/sale/{id}")
            .buildAndExpand(sale.id())
            .toUri();
        return ResponseEntity.created(locationOfNewSale).build();
    }

    @Operation(summary = "Get sale by id.", description = "Retrieves sale details by its unique identifier.")
    @GetMapping("/{id}")
    public ResponseEntity<SaleResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(saleService.findById(id));
    }


    @Operation(summary = "Get all sales.", description = "Retrieves a paginated list of all registered sales.")
    @GetMapping
    public ResponseEntity<Page<SaleResponseDTO>> findAll(@ParameterObject @PageableDefault(page = 0, size = 50, sort = "saleDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(saleService.findAll(pageable));
    }
    
    
}
